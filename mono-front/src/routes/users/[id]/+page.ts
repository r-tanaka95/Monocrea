import { error } from '@sveltejs/kit';
import { ApiError, getUser } from '#lib/api.ts';
import type { PageLoad } from './$types';

export const load: PageLoad = async ({ fetch, params }) => {
	try {
		return { user: await getUser(fetch, params.id) };
	} catch (e) {
		if (e instanceof ApiError && e.status === 404) {
			error(404, `User ${params.id} was not found`);
		}
		throw e;
	}
};
