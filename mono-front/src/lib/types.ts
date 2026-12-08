/** A user as returned by the API. IDs are strings, matching json-server. */
export interface User {
	id: string;
	name: string;
	email: string;
}

/** The fields a client sends when creating or updating a user. */
export type UserInput = Omit<User, 'id'>;

/** json-server v1 pagination envelope (`?_page=&_per_page=`). */
export interface Page<T> {
	first: number;
	prev: number | null;
	next: number | null;
	last: number;
	pages: number;
	items: number;
	data: T[];
}

export type SortField = 'id' | 'name' | 'email';

export interface UserSearch {
	id: string;
	name: string;
	/** json-server sort syntax: `name` ascending, `-name` descending. */
	sort: string;
	page: number;
	perPage: number;
}

/** Page sizes offered on the search screen. */
export const PER_PAGE_OPTIONS = [5, 10, 20, 50];
export const DEFAULT_PER_PAGE = 10;
