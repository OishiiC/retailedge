export interface User {
    id: string;
    email: string;
    name: string;
    roles: string[];
}

export interface LoginRequest {
    email: string;
    password: string;
}

export interface RegisterRequest {
    name: string;
    email: string;
    password: string;
}

export interface JwtResponse {
    token: string;
    id: string;
    email: string;
    name: string;
    roles: string[];
}
