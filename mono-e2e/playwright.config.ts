import { defineConfig, devices } from '@playwright/test';
import { API_TARGET as target, API_URL, FRONT_PORT, FRONT_URL } from './support/env';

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
		trace: 'on',
		screenshot: 'only-on-failure'
	},
	projects: [
		{ name: 'chromium', use: { ...devices['Desktop Chrome'] } },
		{ name: 'firefox', use: { ...devices['Desktop Firefox'] } }
	],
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
			command: `${target === 'mock' ? 'pnpm dev:mock' : 'pnpm dev'} --port ${FRONT_PORT} --strictPort`,
			cwd: '../mono-front',
			url: FRONT_URL,
			reuseExistingServer: !process.env.CI
		}
	]
});
