export interface User {
	id: string;
	name: string;
	email: string;
}

export type UserInput = Omit<User, 'id'>;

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
	sort: string;
	page: number;
	perPage: number;
}

export const PER_PAGE_OPTIONS = [5, 10, 20, 50];
export const DEFAULT_PER_PAGE = 10;
