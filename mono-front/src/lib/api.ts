import type { Page, User, UserInput, UserSearch } from './types';

/**
 * Base URL of the REST API.
 * - `pnpm dev`      -> Quarkus backend (http://localhost:8080, the default)
 * - `pnpm dev:mock` -> json-server    (http://localhost:3000, set in .env.mock)
 */
export const API_BASE_URL: string =
	(import.meta.env.VITE_API_BASE_URL as string | undefined) ?? 'http://localhost:8080';

type Fetch = typeof fetch;

export class ApiError extends Error {
	constructor(
		public readonly status: number,
		message: string
	) {
		super(message);
	}
}

async function request<T>(fetchFn: Fetch, path: string, init?: RequestInit): Promise<T> {
	const res = await fetchFn(`${API_BASE_URL}${path}`, {
		...init,
		headers: { 'Content-Type': 'application/json', Accept: 'application/json' }
	});
	if (!res.ok) {
		let message = `${res.status} ${res.statusText}`;
		try {
			const body = (await res.json()) as { error?: string };
			if (body.error) message = body.error;
		} catch {
			// The body was not JSON; keep the status text.
		}
		throw new ApiError(res.status, message);
	}
	return (await res.json()) as T;
}

/** Builds the json-server style query string for a user search. */
export function toQuery(search: UserSearch): string {
	const params = new URLSearchParams();
	if (search.id.trim()) params.set('id', search.id.trim());
	if (search.name.trim()) params.set('name:contains', search.name.trim());
	if (search.sort) params.set('_sort', search.sort);
	params.set('_page', String(search.page));
	params.set('_per_page', String(search.perPage));
	return params.toString();
}

export function searchUsers(fetchFn: Fetch, search: UserSearch): Promise<Page<User>> {
	return request<Page<User>>(fetchFn, `/users?${toQuery(search)}`);
}

export function getUser(fetchFn: Fetch, id: string): Promise<User> {
	return request<User>(fetchFn, `/users/${encodeURIComponent(id)}`);
}

export function createUser(fetchFn: Fetch, input: UserInput): Promise<User> {
	return request<User>(fetchFn, '/users', { method: 'POST', body: JSON.stringify(input) });
}

export function updateUser(fetchFn: Fetch, id: string, input: UserInput): Promise<User> {
	return request<User>(fetchFn, `/users/${encodeURIComponent(id)}`, {
		method: 'PUT',
		body: JSON.stringify(input)
	});
}

export function deleteUser(fetchFn: Fetch, id: string): Promise<User> {
	return request<User>(fetchFn, `/users/${encodeURIComponent(id)}`, { method: 'DELETE' });
}
