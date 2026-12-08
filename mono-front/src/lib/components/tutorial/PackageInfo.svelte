<!-- Tutorial "Props": declaring props with $props(), including defaults and spreads. -->
<script lang="ts">
	interface Props {
		name: string;
		version: number;
		speed?: string;
		website?: string;
	}

	let { name, version, speed = 'unknown', website = 'https://svelte.dev' }: Props = $props();
</script>

<p>
	The <code>{name}</code> package (v{version}) is {speed} fast.
	<!-- eslint-disable-next-line svelte/no-navigation-without-resolve -- external link -->
	<a href={website} rel="external">Learn more</a>
</p>
