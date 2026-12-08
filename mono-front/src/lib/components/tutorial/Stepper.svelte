<!-- Tutorial "Events": component events are callback props. -->
<script lang="ts">
	let { increment, decrement }: { increment: () => void; decrement: () => void } = $props();
</script>

<button type="button" onclick={decrement}>-1</button>
<button type="button" onclick={increment}>+1</button>
