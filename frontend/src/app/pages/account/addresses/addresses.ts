import { Component, computed, ElementRef, inject, OnInit, signal, viewChild } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Address } from '../../../services/address';
import { AddressRequest, AddressResponse } from '../../../models/address';
import { ApiError } from '../../../interceptors/error-interceptor';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-addresses',
  styleUrl: './addresses.css',
  templateUrl: './addresses.html',
})
export class Addresses implements OnInit {
  private readonly addressService = inject(Address);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly maxAddresses = 5;
  protected readonly addresses = signal<AddressResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly cepLoading = signal(false);
  protected readonly showForm = signal(false);
  protected readonly editingAddress = signal<AddressResponse | null>(null);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly cepError = signal<string | null>(null);

  protected readonly canAddMore = computed(() => this.addresses().length < this.maxAddresses);
  private readonly numberInput = viewChild<ElementRef<HTMLInputElement>>('numberInput');
  protected readonly highlightNumber = signal(false);
  private lastFetchedCep = '';

  protected readonly form = this.fb.group({
    recipientName: ['', [Validators.required, Validators.maxLength(120)]],
    contactPhone: ['', [Validators.required, Validators.pattern(/^\d{10,15}$/)]],
    cep: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
    street: ['', [Validators.required, Validators.maxLength(150)]],
    number: ['', [Validators.maxLength(20)]],
    buildingComplement: ['', [Validators.maxLength(100)]],
    district: ['', [Validators.required, Validators.maxLength(100)]],
    city: ['', [Validators.required, Validators.maxLength(100)]],
    state: ['', [Validators.required, Validators.pattern(/^[A-Za-z]{2}$/)]],
    isDefault: [false],
  });

  ngOnInit(): void {
    this.loadAddresses();
  }

  protected loadAddresses(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.addressService.findAll().subscribe({
      next: (list) => {
        this.addresses.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('Não foi possível carregar seus endereços.');
        this.loading.set(false);
      },
    });
  }

  protected openCreateForm(): void {
    if (!this.canAddMore()) return;

    this.editingAddress.set(null);
    this.errorMessage.set(null);
    this.cepError.set(null);
    this.highlightNumber.set(false);
    this.lastFetchedCep = '';

    const isFirst = this.addresses().length === 0;
    this.form.reset({
      recipientName: '',
      contactPhone: '',
      cep: '',
      street: '',
      number: '',
      buildingComplement: '',
      district: '',
      city: '',
      state: '',
      isDefault: isFirst,
    });

    if (isFirst) {
      this.form.controls.isDefault.disable();
    } else {
      this.form.controls.isDefault.enable();
    }

    this.showForm.set(true);
  }

  protected openEditForm(address: AddressResponse): void {
    this.editingAddress.set(address);
    this.errorMessage.set(null);
    this.cepError.set(null);
    this.highlightNumber.set(false);
    this.lastFetchedCep = address.cep;

    this.form.reset({
      recipientName: address.recipientName,
      contactPhone: address.contactPhone,
      cep: address.cep,
      street: address.street,
      number: address.number ?? '',
      buildingComplement: address.buildingComplement ?? '',
      district: address.district,
      city: address.city,
      state: address.state,
      isDefault: address.isDefault,
    });

    if (address.isDefault) {
      this.form.controls.isDefault.disable();
    } else {
      this.form.controls.isDefault.enable();
    }

    this.showForm.set(true);
  }

  protected closeForm(): void {
    this.showForm.set(false);
    this.editingAddress.set(null);
    this.cepError.set(null);
    this.highlightNumber.set(false);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.errorMessage.set(null);

    const raw = this.form.getRawValue();
    const payload: AddressRequest = {
      recipientName: raw.recipientName.trim(),
      contactPhone: raw.contactPhone,
      cep: raw.cep,
      street: raw.street.trim(),
      number: raw.number.trim() || null,
      buildingComplement: raw.buildingComplement.trim() || null,
      district: raw.district.trim(),
      city: raw.city.trim(),
      state: raw.state.trim().toUpperCase(),
      isDefault: raw.isDefault,
    };

    const editing = this.editingAddress();
    const request$ = editing
      ? this.addressService.update(editing.id, payload)
      : this.addressService.create(payload);

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.closeForm();
        this.loadAddresses();
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMessage.set(err.error?.message || 'Erro ao salvar endereço.');
      },
    });
  }

  private lookupCep(cep: string): void {
    this.cepLoading.set(true);
    this.addressService.fetchCep(cep).subscribe({
      next: (data) => {
        this.cepLoading.set(false);
        if (data.erro) {
          this.cepError.set('CEP não encontrado.');
          return;
        }

        this.form.patchValue({
          street: data.logradouro || this.form.controls.street.value,
          district: data.bairro || this.form.controls.district.value,
          city: data.localidade || this.form.controls.city.value,
          state: data.uf || this.form.controls.state.value,
        });

        this.highlightNumber.set(true);
        this.numberInput()?.nativeElement.focus();
      },
      error: () => {
        this.cepLoading.set(false);
        this.cepError.set('Erro ao consultar o CEP. Preencha manualmente.');
      },
    });
  }

  protected onCepInput(): void {
    const raw = this.form.controls.cep.value;
    const digits = raw.replace(/\D/g, '').slice(0, 8);

    if (raw != digits) {
      this.form.controls.cep.setValue(digits, { emitEvent: false });
    }

    this.cepError.set(null);

    if (digits.length === 8 && digits !== this.lastFetchedCep) {
      this.lastFetchedCep = digits;
      this.lookupCep(digits);
    }
  }

  protected onPhoneInput(): void {
    const raw = this.form.controls.contactPhone.value;
    const digits = raw.replace(/\D/g, '').slice(0, 15);

    if (raw !== digits) {
      this.form.controls.contactPhone.setValue(digits, { emitEvent: false });
    }
  }

  protected setAsDefault(id: number): void {
    this.errorMessage.set(null);
    this.addressService.setAsDefault(id).subscribe({
      next: () => this.loadAddresses(),
      error: (err: ApiError) => this.errorMessage.set(err.message),
    });
  }

  protected deleteAddress(address: AddressResponse): void {
    const confirmed = confirm(`Remover o endereço de ${address.recipientName}?`);
    if (!confirmed) return;

    this.errorMessage.set(null);
    this.addressService.delete(address.id).subscribe({
      next: () => this.loadAddresses(),
      error: (err: ApiError) => this.errorMessage.set(err.message),
    });
  }

  protected formatCep(cep: string): string {
    return cep.length === 8 ? `${cep.slice(0, 5)}-${cep.slice(5)}` : cep;
  }

  protected formatPhone(phone: string): string {
    if (phone.length === 11) {
      return `(${phone.slice(0, 2)}) ${phone.slice(2, 7)}-${phone.slice(7)}`;
    }

    if (phone.length === 10) {
      return `(${phone.slice(0, 2)}) ${phone.slice(2, 6)}-${phone.slice(6)}`;
    }

    return phone;
  }
}
