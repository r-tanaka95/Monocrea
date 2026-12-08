import { defineConfig, devices } from '@playwright/test';
import { API_TARGET as target, API_URL, FRONT_URL } from './support/env';

const isWindows = process.platform === 'win32';
const mvnw = isWindows ? 'mvnw.cmd' : './mvnw';

export default defineConfig({
	testDir: './tests',
	fullyParallel: true,
	forbidOnly: !!process.env.CI,
	retries: process.env.CI ? 2 : 0,
	workers: process.env.CI ? 1 : undefined,
	reporter: [['list'], ['html', { open: 'never' }]],
	use: {
		baseURL: FRONT_URL,
		// Record a trace for every test so the results can be checked in the Trace Viewer
		// (`pnpm exec playwright show-trace` or the HTML report).
		trace: 'on',
		screenshot: 'only-on-failure'
	},
	projects: [
		{ name: 'chromium', use: { ...devices['Desktop Chrome'] } },
		{ name: 'firefox', use: { ...devices['Desktop Firefox'] } }
	],
	// Start the API and the frontend unless they are already running.
	webServer: [
		target === 'mock'
			? {
					command: 'pnpm mock:api',
					cwd: '../mono-front',
					url: `${API_URL}/users`,
					reuseExistingServer: !process.env.CI
				}
			: {
					command: `${mvnw} quarkus:dev -Dquarkus.console.enabled=false`,
					cwd: '../mono-back',
					url: `${API_URL}/users`,
					reuseExistingServer: !process.env.CI,
					timeout: 300_000
				},
		{
			command: target === 'mock' ? 'pnpm dev:mock --port 5173' : 'pnpm dev --port 5173',
			cwd: '../mono-front',
			url: FRONT_URL,
			reuseExistingServer: !process.env.CI
		}
	]
});
