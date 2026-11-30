import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AddressRequest, AddressResponse, ViaCepResponse } from '../models/address';

@Injectable({ providedIn: 'root' })
export class Address {
  private readonly http = inject(HttpClient);
  private readonly address_path = '/addresses';

  findAll(): Observable<AddressResponse[]> {
    return this.http.get<AddressResponse[]>(this.address_path);
  }

  create(payload: AddressRequest): Observable<AddressResponse> {
    return this.http.post<AddressResponse>(this.address_path, payload);
  }

  update(id: number, payload: AddressRequest): Observable<AddressResponse> {
    return this.http.put<AddressResponse>(`${this.address_path}/${id}`, payload);
  }

  setAsDefault(id: number): Observable<AddressResponse> {
    return this.http.patch<AddressResponse>(`${this.address_path}/${id}/default`, {});
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.address_path}/${id}`);
  }

  fetchCep(cep: string): Observable<ViaCepResponse> {
    const cleanCep = cep.replace(/\D/g, '');
    return this.http.get<ViaCepResponse>(`https://viacep.com.br/ws/${cleanCep}/json/`);
  }
}
