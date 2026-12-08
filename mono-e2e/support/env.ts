export const API_TARGET: 'mock' | 'quarkus' = process.env.API_TARGET === 'mock' ? 'mock' : 'quarkus';

export const FRONT_URL = process.env.FRONT_URL ?? 'http://localhost:5173';

export const API_URL =
	process.env.API_URL ?? (API_TARGET === 'mock' ? 'http://localhost:3000' : 'http://localhost:8080');
