export const API_TARGET: 'mock' | 'quarkus' = process.env.API_TARGET === 'mock' ? 'mock' : 'quarkus';

// mock mode uses another port so it never reuses a dev server connected to Quarkus
export const FRONT_PORT = API_TARGET === 'mock' ? 5174 : 5173;

export const FRONT_URL = process.env.FRONT_URL ?? `http://localhost:${FRONT_PORT}`;

export const API_URL =
	process.env.API_URL ?? (API_TARGET === 'mock' ? 'http://localhost:3000' : 'http://localhost:8080');
