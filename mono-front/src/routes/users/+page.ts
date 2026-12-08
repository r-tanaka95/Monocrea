import { searchUsers } from '#lib/api.ts';
import { DEFAULT_PER_PAGE, PER_PAGE_OPTIONS, type UserSearch } from '#lib/types.ts';
import type { PageLoad } from './$types';

function positiveInt(value: string | null, fallback: number): number {
	const n = Number.parseInt(value ?? '', 10);
	return Number.isFinite(n) && n > 0 ? n : fallback;
}

/** The search state lives in the URL, so results survive reloads and can be bookmarked. */
export const load: PageLoad = async ({ fetch, url }) => {
	const params = url.searchParams;
	const perPage = positiveInt(params.get('perPage'), DEFAULT_PER_PAGE);
	const search: UserSearch = {
		id: params.get('id') ?? '',
		name: params.get('name') ?? '',
		sort: params.get('sort') ?? 'id',
		page: positiveInt(params.get('page'), 1),
		perPage: PER_PAGE_OPTIONS.includes(perPage) ? perPage : DEFAULT_PER_PAGE
	};
	return { search, result: await searchUsers(fetch, search) };
};
