<script lang="ts">
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { createUser } from '#lib/api.ts';
	import UserForm from '#lib/components/UserForm.svelte';
	import type { UserInput } from '#lib/types.ts';

	async function create(input: UserInput) {
		const user = await createUser(fetch, input);
		await goto(resolve('/users/[id]?created=1', { id: user.id }));
	}
</script>

<svelte:head>
	<title>New User | User Management</title>
</svelte:head>

<h1>New User</h1>

<UserForm submitLabel="Register" onsubmit={create} />

<p><a href={resolve('/users')}>Back to search</a></p>
