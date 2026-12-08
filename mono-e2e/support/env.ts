/**
 * API_TARGET selects the REST API behind the frontend:
 *   - "quarkus" (default): mono-back on http://localhost:8080 (PostgreSQL must be running)
 *   - "mock":              json-server on http://localhost:3000
 */
export const API_TARGET: 'mock' | 'quarkus' = process.env.API_TARGET === 'mock' ? 'mock' : 'quarkus';

export const FRONT_URL = process.env.FRONT_URL ?? 'http://localhost:5173';

export const API_URL =
	process.env.API_URL ?? (API_TARGET === 'mock' ? 'http://localhost:3000' : 'http://localhost:8080');
