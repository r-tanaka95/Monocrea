<!--
  Svelte Tutorial (https://svelte.dev/tutorial/svelte/welcome-to-svelte),
  "Introduction" through "Bindings", collected on one page.
-->
<script lang="ts">
	import PackageInfo from '#lib/components/tutorial/PackageInfo.svelte';
	import Stepper from '#lib/components/tutorial/Stepper.svelte';
	import logo from '#lib/assets/favicon.svg';

	// --- Introduction ---
	const name = 'Svelte';
	const src = logo;
	const htmlString = 'this string contains some <strong>HTML!!!</strong>';

	// --- Reactivity: $state, deep state, $derived, $effect ---
	let count = $state(0);
	let numbers = $state([1, 2, 3, 4]);
	let total = $derived(numbers.reduce((t, n) => t + n, 0));
	let elapsed = $state(0);
	let interval = $state(1000);

	$effect(() => {
		const id = setInterval(() => (elapsed += 1), interval);
		return () => clearInterval(id);
	});

	// --- Props ---
	const pkg = { name: 'svelte', version: 5, speed: 'blazing', website: 'https://svelte.dev' };

	// --- Logic: if / each / await ---
	const colors = ['red', 'orange', 'yellow', 'green', 'blue', 'indigo', 'violet'];
	let selected = $state(colors[0]);

	function getRandomNumber(): Promise<number> {
		return new Promise((resolve, reject) =>
			setTimeout(() => {
				const n = Math.random();
				if (n < 0.1) reject(new Error('Unlucky! Try again.'));
				else resolve(Math.round(n * 100));
			}, 500)
		);
	}
	let promise = $state(getRandomNumber());

	// --- Events ---
	let m = $state({ x: 0, y: 0 });
	let stepperValue = $state(0);

	// --- Bindings ---
	let typed = $state('world');
	let a = $state(1);
	let b = $state(2);
	let yes = $state(false);
	let scoops = $state(1);
	let flavours = $state<string[]>([]);
	const flavourOptions = ['cookies and cream', 'mint choc chip', 'raspberry ripple'];
	let question = $state('What is your favourite framework?');
	let notes = $state('Some *markdown*-free notes');
</script>

<svelte:head>
	<title>Svelte Tutorial | User Management</title>
</svelte:head>

<h1>Svelte Tutorial</h1>

<section>
	<h2>Introduction</h2>
	<h3>Hello {name.toUpperCase()}!</h3>
	<img {src} alt="{name} logo" width="32" />
	<p class="styled">This paragraph is styled with scoped CSS.</p>
	<!-- eslint-disable-next-line svelte/no-at-html-tags -- static, trusted string from the tutorial -->
	<p>{@html htmlString}</p>
</section>

<section>
	<h2>Reactivity</h2>
	<button type="button" onclick={() => count++}>
		Clicked {count}
		{count === 1 ? 'time' : 'times'}
	</button>
	<p>{numbers.join(' + ')} = {total}</p>
	<button type="button" onclick={() => numbers.push(numbers.length + 1)}>Add a number</button>
	<p>
		Elapsed: {elapsed}s (interval {interval}ms)
		<button type="button" onclick={() => (interval /= 2)}>speed up</button>
		<button type="button" onclick={() => (interval *= 2)}>slow down</button>
	</p>
</section>

<section>
	<h2>Props</h2>
	<PackageInfo {...pkg} />
	<PackageInfo name="kit" version={3} />
</section>

<section>
	<h2>Logic</h2>
	{#if count > 10}
		<p>{count} is greater than 10</p>
	{:else if count < 5}
		<p>{count} is less than 5</p>
	{:else}
		<p>{count} is between 5 and 10</p>
	{/if}

	<div class="colors">
		{#each colors as color, i (color)}
			<button
				type="button"
				style="background: {color}"
				aria-label={color}
				aria-current={selected === color}
				onclick={() => (selected = color)}
			>
				{i + 1}
			</button>
		{/each}
	</div>
	<p>Selected: <span style="color: {selected}">{selected}</span></p>

	<button type="button" onclick={() => (promise = getRandomNumber())}>
		Generate random number
	</button>
	{#await promise}
		<p>...waiting</p>
	{:then n}
		<p>The number is {n}</p>
	{:catch error}
		<p class="err">{error.message}</p>
	{/await}
</section>

<section>
	<h2>Events</h2>
	<div
		class="pointer-area"
		role="presentation"
		onpointermove={(e) => {
			m.x = e.offsetX;
			m.y = e.offsetY;
		}}
	>
		The pointer is at {Math.round(m.x)} x {Math.round(m.y)}
	</div>
	<p>
		Stepper value: {stepperValue}
		<Stepper increment={() => (stepperValue += 1)} decrement={() => (stepperValue -= 1)} />
	</p>
	<button
		type="button"
		onclick={() => alert('clicked')}
		onclickcapture={() => console.log('capture')}
	>
		Inline handler
	</button>
</section>

<section>
	<h2>Bindings</h2>
	<p><input bind:value={typed} /> Hello {typed}!</p>
	<p>
		<input type="number" bind:value={a} min="0" max="10" />
		<input type="range" bind:value={a} min="0" max="10" />
		+
		<input type="number" bind:value={b} min="0" max="10" />
		= {a + b}
	</p>
	<p>
		<label><input type="checkbox" bind:checked={yes} /> Yes! Send me regular email spam</label>
		{yes ? 'Thank you.' : 'You must opt in to continue.'}
	</p>
	<fieldset>
		<legend>Scoops</legend>
		{#each [1, 2, 3] as n (n)}
			<label><input type="radio" name="scoops" value={n} bind:group={scoops} /> {n}</label>
		{/each}
	</fieldset>
	<fieldset>
		<legend>Flavours</legend>
		{#each flavourOptions as flavour (flavour)}
			<label><input type="checkbox" value={flavour} bind:group={flavours} /> {flavour}</label>
		{/each}
	</fieldset>
	<p>
		{scoops}
		{scoops === 1 ? 'scoop' : 'scoops'} of {flavours.join(', ') || 'nothing'}
	</p>
	<p>
		<select bind:value={question}>
			<option>What is your favourite framework?</option>
			<option>What is your favourite language?</option>
		</select>
		{question}
	</p>
	<textarea bind:value={notes} rows="2" cols="40"></textarea>
	<p>{notes.length} characters</p>
</section>

<style>
	section {
		border-top: 1px solid #e5e7eb;
		padding: 0.5rem 0 1rem;
	}
	.styled {
		color: goldenrod;
		font-family: 'Comic Sans MS', cursive;
	}
	.colors {
		display: flex;
		gap: 0.25rem;
	}
	.colors button[aria-current='true'] {
		outline: 3px solid #111;
	}
	.pointer-area {
		height: 6rem;
		background: #f3f4f6;
		padding: 0.5rem;
	}
	.err {
		color: #b00020;
	}
</style>
