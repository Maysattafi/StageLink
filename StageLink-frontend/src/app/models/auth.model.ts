
export interface AuthResponse {
  id: number;
  name: string;
  email: string;
  role: string;
  token: string;
}

export interface RegisterRequest {
  firstName?: string;
  lastName?: string;
  companyName?: string;
  email: string;
  password: string;
  university?: string;
  fieldOfStudy?: string;
  description?: string;
  address?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}
