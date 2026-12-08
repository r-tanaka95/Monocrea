<script lang="ts">
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import { deleteUser, updateUser } from '#lib/api.ts';
	import UserForm from '#lib/components/UserForm.svelte';
	import type { UserInput } from '#lib/types.ts';
	import type { PageProps } from './$types';

	let { data }: PageProps = $props();

	// Follows the loaded user, but can be overwritten locally after an update.
	let user = $derived(data.user);

	let message = $state(page.url.searchParams.get('created') ? 'User registered.' : '');
	let deleteError = $state('');
	let deleting = $state(false);

	async function update(input: UserInput) {
		message = '';
		user = await updateUser(fetch, user.id, input);
		message = 'User updated.';
	}

	async function remove() {
		if (!confirm(`Delete user "${user.name}"?`)) return;
		deleting = true;
		deleteError = '';
		try {
			await deleteUser(fetch, user.id);
			await goto(resolve('/users'));
		} catch (e) {
			deleteError = e instanceof Error ? e.message : String(e);
		} finally {
			deleting = false;
		}
	}
</script>

<svelte:head>
	<title>User {user.id} | User Management</title>
</svelte:head>

<h1>User Detail</h1>

<p class="id">User ID: <strong data-testid="user-id">{user.id}</strong></p>

{#if message}
	<p class="message" role="status">{message}</p>
{/if}

{#key user.id}
	<UserForm initial={user} submitLabel="Update" onsubmit={update} />
{/key}

<div class="danger">
	<button type="button" class="delete" onclick={remove} disabled={deleting}>Delete</button>
	{#if deleteError}
		<p class="error" role="alert">{deleteError}</p>
	{/if}
</div>

<p><a href={resolve('/users')}>Back to search</a></p>

<style>
	.id {
		color: #4b5563;
		margin: -0.75rem 0 1.25rem;
	}
	.message {
		color: #065f46;
		background: #d1fae5;
		border-radius: 6px;
		padding: 0.6rem 0.9rem;
		max-width: 28rem;
		box-sizing: border-box;
	}
	.danger {
		margin-top: 1.25rem;
	}
	.delete {
		background: #fff;
		border-color: #fca5a5;
		color: #b91c1c;
	}
	.delete:hover:not(:disabled) {
		background: #fef2f2;
	}
	.error {
		color: #b91c1c;
	}
</style>
