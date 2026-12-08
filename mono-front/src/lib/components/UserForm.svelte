<script lang="ts">
	import type { UserInput } from '#lib/types.ts';

	interface Props {
		initial?: UserInput;
		submitLabel: string;
		onsubmit: (input: UserInput) => Promise<void>;
	}

	let { initial = { name: '', email: '' }, submitLabel, onsubmit }: Props = $props();

	// Editable copies of the initial values; the form owns these after mount.
	// svelte-ignore state_referenced_locally
	let name = $state(initial.name);
	// svelte-ignore state_referenced_locally
	let email = $state(initial.email);
	let submitting = $state(false);
	let error = $state('');

	const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

	function validate(): string {
		if (!name.trim()) return 'Name is required.';
		if (name.trim().length > 100) return 'Name must be 100 characters or fewer.';
		if (!email.trim()) return 'Email is required.';
		if (!EMAIL_PATTERN.test(email.trim())) return 'Email is not a valid address.';
		return '';
	}

	async function handleSubmit(event: SubmitEvent) {
		event.preventDefault();
		error = validate();
		if (error) return;
		submitting = true;
		try {
			await onsubmit({ name: name.trim(), email: email.trim() });
		} catch (e) {
			error = e instanceof Error ? e.message : String(e);
		} finally {
			submitting = false;
		}
	}
</script>

<form class="user-form" onsubmit={handleSubmit} novalidate>
	<label>
		Name
		<input name="name" bind:value={name} maxlength="100" autocomplete="off" />
	</label>
	<label>
		Email
		<input name="email" type="email" bind:value={email} autocomplete="off" />
	</label>

	{#if error}
		<p class="error" role="alert">{error}</p>
	{/if}

	<div class="actions">
		<button type="submit" disabled={submitting}>{submitLabel}</button>
	</div>
</form>

<style>
	.user-form {
		display: grid;
		gap: 1rem;
		max-width: 28rem;
		padding: 1.5rem;
		background: #fff;
		border: 1px solid #e5e7eb;
		border-radius: 8px;
	}
	label {
		display: grid;
		gap: 0.3rem;
		font-size: 0.875rem;
		font-weight: 600;
	}
	input {
		font-size: 1rem;
		font-weight: normal;
	}
	.error {
		color: #b91c1c;
		margin: 0;
		font-size: 0.875rem;
	}
</style>
