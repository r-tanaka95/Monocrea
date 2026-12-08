<script lang="ts">
	import favicon from '#lib/assets/favicon.svg';
	import { onMount } from 'svelte';
	import { resolve } from '$app/paths';
	import type { LayoutProps } from './$types';

	let { children }: LayoutProps = $props();

	// Marks the page as interactive; E2E tests wait for this before clicking.
	onMount(() => {
		document.body.dataset.hydrated = 'true';
	});
</script>

<svelte:head>
	<link rel="icon" href={favicon} />
	<title>mono-front</title>
</svelte:head>

<header>
	<nav>
		<a href={resolve('/')}>Home</a>
		<a href={resolve('/users')}>User Search</a>
		<a href={resolve('/users/new')}>New User</a>
		<a href={resolve('/tutorial')}>Tutorial</a>
	</nav>
</header>

<main>
	{@render children()}
</main>

<style>
	:global(body) {
		font-family: system-ui, sans-serif;
		margin: 0;
		color: #222;
	}
	:global(button) {
		font: inherit;
		padding: 0.35rem 0.9rem;
		cursor: pointer;
	}
	header {
		background: #1f2937;
		padding: 0.75rem 1.5rem;
	}
	nav {
		display: flex;
		gap: 1.25rem;
	}
	nav a {
		color: #fff;
		text-decoration: none;
	}
	nav a:hover {
		text-decoration: underline;
	}
	main {
		padding: 1.5rem;
		max-width: 60rem;
	}
</style>
