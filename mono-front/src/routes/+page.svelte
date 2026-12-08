<script lang="ts">
	import { resolve } from '$app/paths';
	import { API_BASE_URL } from '#lib/api.ts';
</script>

<h1>Welcome to SvelteKit</h1>
<p>Monocrea technical training: user management.</p>

<ul>
	<li><a href={resolve('/users')}>User Search</a>: search, sort and paginate users</li>
	<li><a href={resolve('/users/new')}>New User</a>: register a user</li>
	<li>
		<a href={resolve('/tutorial')}>Svelte Tutorial</a>: exercises from Introduction to Bindings
	</li>
</ul>

<p>API: <code>{API_BASE_URL}</code></p>
