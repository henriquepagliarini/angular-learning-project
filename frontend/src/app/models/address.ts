export interface AddressResponse {
  id: number;
  recipientName: string;
  contactPhone: string;
  cep: string;
  state: string;
  city: string;
  district: string;
  street: string;
  number?: string | null;
  buildingComplement: string | null;
  isDefault: boolean;
}

export interface AddressRequest {
  recipientName: string;
  contactPhone: string;
  cep: string;
  state: string;
  city: string;
  district: string;
  street: string;
  number?: string | null;
  buildingComplement?: string | null;
  isDefault?: boolean;
}

export interface ViaCepResponse {
  cep: string;
  logradouro: string;
  complemento: string;
  bairro: string;
  localidade: string;
  uf: string;
  erro?: boolean;
}
