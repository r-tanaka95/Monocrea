import { test as base, expect, type APIRequestContext, type Page } from '@playwright/test';
import { API_URL } from './env';

export interface User {
	id: string;
	name: string;
	email: string;
}

/** Creates test data directly through the REST API and removes it after each test. */
export class UserApi {
	private readonly created = new Set<string>();

	constructor(private readonly request: APIRequestContext) {}

	async create(name: string, email = `${name.toLowerCase().replace(/\W+/g, '.')}@example.com`) {
		const res = await this.request.post(`${API_URL}/users`, { data: { name, email } });
		expect(res.status(), await res.text()).toBe(201);
		const user = (await res.json()) as User;
		this.created.add(user.id);
		return user;
	}

	/** Remembers an ID created through the UI so it is cleaned up too. */
	track(id: string) {
		this.created.add(id);
	}

	async get(id: string) {
		return this.request.get(`${API_URL}/users/${encodeURIComponent(id)}`);
	}

	async cleanup() {
		for (const id of this.created) {
			// Already-deleted users return 404, which is fine here.
			await this.request.delete(`${API_URL}/users/${encodeURIComponent(id)}`);
		}
		this.created.clear();
	}
}

/**
 * Opens a page and waits until SvelteKit has hydrated it.
 * Clicking before hydration would submit forms as plain HTML instead of running the app's code.
 */
export async function open(page: Page, path: string) {
	const response = await page.goto(path);
	await waitForApp(page);
	return response;
}

export async function waitForApp(page: Page) {
	await page.locator('body[data-hydrated="true"]').waitFor();
}

/** A token unique to one test, so parallel tests never see each other's data. */
function uniqueToken(): string {
	return `e2e${Date.now().toString(36)}${Math.random().toString(36).slice(2, 7)}`;
}

export const test = base.extend<{ users: UserApi; token: string }>({
	users: async ({ request }, use) => {
		const api = new UserApi(request);
		await use(api);
		await api.cleanup();
	},
	// eslint-disable-next-line no-empty-pattern
	token: async ({}, use) => {
		await use(uniqueToken());
	}
});

export { expect };
