<script lang="ts">
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { PER_PAGE_OPTIONS, type SortField, type UserSearch } from '#lib/types.ts';
	import type { PageProps } from './$types';

	let { data }: PageProps = $props();

	// Form inputs start from the URL and are edited locally until "Search" is pressed.
	// svelte-ignore state_referenced_locally
	let id = $state(data.search.id);
	// svelte-ignore state_referenced_locally
	let name = $state(data.search.name);

	const columns: { field: SortField; label: string }[] = [
		{ field: 'id', label: 'ID' },
		{ field: 'name', label: 'Name' },
		{ field: 'email', label: 'Email' }
	];

	// The search the user last asked for. It follows the loaded data, but is updated as soon as a
	// navigation starts, so a second action before the first finishes builds on the newest state.
	let requested = $derived(data.search);

	let sortField = $derived(data.search.sort.replace(/^-/, ''));
	let sortDesc = $derived(data.search.sort.startsWith('-'));

	function navigate(patch: Partial<UserSearch>) {
		const next = { ...requested, ...patch };
		requested = next;
		const query: Record<string, string> = {
			...(next.id ? { id: next.id } : {}),
			...(next.name ? { name: next.name } : {}),
			sort: next.sort,
			page: String(next.page),
			perPage: String(next.perPage)
		};
		return goto(resolve(`/users?${new URLSearchParams(query).toString()}`), { reset: false });
	}

	function search(event: SubmitEvent) {
		event.preventDefault();
		return navigate({ id: id.trim(), name: name.trim(), page: 1 });
	}

	function clear() {
		id = '';
		name = '';
		return navigate({ id: '', name: '', page: 1 });
	}

	function sortBy(field: SortField) {
		const desc = sortField === field ? !sortDesc : false;
		return navigate({ sort: desc ? `-${field}` : field, page: 1 });
	}

	function sortIndicator(field: SortField): string {
		if (sortField !== field) return '';
		return sortDesc ? ' ▼' : ' ▲';
	}

	function ariaSort(field: SortField): 'ascending' | 'descending' | 'none' {
		if (sortField !== field) return 'none';
		return sortDesc ? 'descending' : 'ascending';
	}

	// Show at most 7 page buttons around the current page.
	let pageNumbers = $derived.by(() => {
		const { pages } = data.result;
		const current = Math.min(data.search.page, pages);
		const start = Math.max(1, Math.min(current - 3, pages - 6));
		const end = Math.min(pages, start + 6);
		return Array.from({ length: end - start + 1 }, (_, i) => start + i);
	});
	let currentPage = $derived(Math.min(data.search.page, data.result.pages));
</script>

<svelte:head>
	<title>User Search | User Management</title>
</svelte:head>

<h1>User Search</h1>

<form class="search" onsubmit={search} role="search">
	<label>
		User ID
		<input name="id" bind:value={id} autocomplete="off" />
	</label>
	<label>
		User Name
		<input name="name" bind:value={name} autocomplete="off" />
	</label>
	<div class="buttons">
		<button type="submit">Search</button>
		<button type="button" onclick={clear}>Clear</button>
		<a class="new" href={resolve('/users/new')}>New User</a>
	</div>
</form>

<div class="summary">
	<span>{data.result.items} user(s) found</span>
	<label>
		Per page
		<select
			name="perPage"
			value={data.search.perPage}
			onchange={(e) => navigate({ perPage: Number(e.currentTarget.value), page: 1 })}
		>
			{#each PER_PAGE_OPTIONS as n (n)}
				<option value={n}>{n}</option>
			{/each}
		</select>
	</label>
</div>

{#if data.result.data.length === 0}
	<p class="empty">No users match the search conditions.</p>
{:else}
	<table>
		<thead>
			<tr>
				{#each columns as col (col.field)}
					<th aria-sort={ariaSort(col.field)}>
						<button type="button" class="sort" onclick={() => sortBy(col.field)}>
							{col.label}{sortIndicator(col.field)}
						</button>
					</th>
				{/each}
				<th>Detail</th>
			</tr>
		</thead>
		<tbody>
			{#each data.result.data as user (user.id)}
				<tr>
					<td>{user.id}</td>
					<td>{user.name}</td>
					<td>{user.email}</td>
					<td>
						<a href={resolve('/users/[id]', { id: user.id })} aria-label="Detail of {user.name}">
							Detail
						</a>
					</td>
				</tr>
			{/each}
		</tbody>
	</table>
{/if}

<nav class="pagination" aria-label="Pagination">
	<button type="button" disabled={data.result.prev === null} onclick={() => navigate({ page: 1 })}>
		First
	</button>
	<button
		type="button"
		disabled={data.result.prev === null}
		onclick={() => navigate({ page: data.result.prev ?? 1 })}
	>
		Prev
	</button>
	{#each pageNumbers as n (n)}
		<button
			type="button"
			class:current={n === currentPage}
			aria-current={n === currentPage ? 'page' : undefined}
			onclick={() => navigate({ page: n })}
		>
			{n}
		</button>
	{/each}
	<button
		type="button"
		disabled={data.result.next === null}
		onclick={() => navigate({ page: data.result.next ?? data.result.last })}
	>
		Next
	</button>
	<button
		type="button"
		disabled={data.result.next === null}
		onclick={() => navigate({ page: data.result.last })}
	>
		Last
	</button>
	<span class="page-info">Page {currentPage} / {data.result.pages}</span>
</nav>

<style>
	.search {
		display: flex;
		flex-wrap: wrap;
		gap: 1rem;
		align-items: end;
		margin-bottom: 1.5rem;
		padding: 1rem 1.25rem;
		background: #fff;
		border: 1px solid #e5e7eb;
		border-radius: 8px;
	}
	.search label {
		display: grid;
		gap: 0.3rem;
		font-size: 0.875rem;
		font-weight: 600;
	}
	.search input {
		width: 14rem;
	}
	.buttons {
		display: flex;
		gap: 0.5rem;
		align-items: center;
	}
	.new {
		margin-left: auto;
		align-self: center;
	}
	.summary {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 0.5rem;
		font-size: 0.875rem;
		color: #4b5563;
	}
	.summary label {
		display: flex;
		gap: 0.5rem;
		align-items: center;
	}
	table {
		width: 100%;
		border-collapse: collapse;
		background: #fff;
		border: 1px solid #e5e7eb;
	}
	th,
	td {
		border-bottom: 1px solid #e5e7eb;
		padding: 0.6rem 0.75rem;
		text-align: left;
	}
	th {
		background: #f3f4f6;
		font-size: 0.875rem;
	}
	tbody tr:hover {
		background: #f9fafb;
	}
	.sort {
		all: unset;
		cursor: pointer;
		font-weight: 600;
	}
	.pagination {
		display: flex;
		gap: 0.35rem;
		align-items: center;
		margin-top: 1rem;
	}
	.pagination button {
		padding: 0.3rem 0.7rem;
	}
	.pagination .current {
		background: #111827;
		border-color: #111827;
		color: #fff;
	}
	.page-info {
		margin-left: 0.75rem;
		font-size: 0.875rem;
		color: #4b5563;
	}
	.empty {
		padding: 1.5rem;
		background: #fff;
		border: 1px solid #e5e7eb;
		color: #6b7280;
		text-align: center;
	}
</style>
