<script lang="ts">
	import favicon from '#lib/assets/favicon.svg';
	import { onMount } from 'svelte';
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import type { LayoutProps } from './$types';

	let { children }: LayoutProps = $props();

	// Used by the E2E tests to wait until the page is interactive.
	onMount(() => {
		document.body.dataset.hydrated = 'true';
	});

	let isNew = $derived(page.url.pathname === resolve('/users/new'));
	let isUsers = $derived(page.url.pathname.startsWith(resolve('/users')) && !isNew);
</script>

<svelte:head>
	<link rel="icon" href={favicon} />
	<title>User Management</title>
</svelte:head>

<header>
	<div class="bar">
		<a class="brand" href={resolve('/users')}>User Management</a>
		<nav>
			<a href={resolve('/users')} class:active={isUsers}>Users</a>
			<a href={resolve('/users/new')} class:active={isNew}>New User</a>
		</nav>
	</div>
</header>

<main>
	{@render children()}
</main>

<style>
	:global(body) {
		font-family:
			system-ui,
			-apple-system,
			'Segoe UI',
			'Hiragino Sans',
			'Noto Sans JP',
			sans-serif;
		margin: 0;
		color: #1f2937;
		background: #f9fafb;
	}
	:global(h1) {
		font-size: 1.5rem;
		margin: 0 0 1.25rem;
	}
	:global(button) {
		font: inherit;
		padding: 0.4rem 1rem;
		border: 1px solid #d1d5db;
		border-radius: 6px;
		background: #fff;
		cursor: pointer;
	}
	:global(button:hover:not(:disabled)) {
		background: #f3f4f6;
	}
	:global(button[type='submit']) {
		background: #2563eb;
		border-color: #2563eb;
		color: #fff;
	}
	:global(button[type='submit']:hover:not(:disabled)) {
		background: #1d4ed8;
	}
	:global(button:disabled) {
		opacity: 0.5;
		cursor: default;
	}
	:global(input),
	:global(select) {
		font: inherit;
		border: 1px solid #d1d5db;
		border-radius: 6px;
		padding: 0.4rem 0.6rem;
		background: #fff;
	}
	:global(a) {
		color: #2563eb;
	}
	header {
		background: #111827;
	}
	.bar {
		max-width: 64rem;
		margin: 0 auto;
		padding: 0 1.5rem;
		height: 3.25rem;
		display: flex;
		align-items: center;
		gap: 2rem;
	}
	.brand {
		color: #fff;
		font-weight: 700;
		text-decoration: none;
	}
	nav {
		display: flex;
		gap: 1.25rem;
	}
	nav a {
		color: #9ca3af;
		text-decoration: none;
	}
	nav a:hover,
	nav a.active {
		color: #fff;
	}
	main {
		max-width: 64rem;
		margin: 0 auto;
		padding: 2rem 1.5rem;
	}
</style>
