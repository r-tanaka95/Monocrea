import { expect, open, test } from '../support/fixtures';

test('sort the result list by clicking column headers', async ({ page, users, token }) => {
	await users.create(`${token} Bravo`, `b.${token}@example.com`);
	await users.create(`${token} Charlie`, `a.${token}@example.com`);
	await users.create(`${token} Alpha`, `c.${token}@example.com`);

	await open(page, `/users?name=${token}`);
	const names = page.getByRole('row').locator('td:nth-child(2)');
	const emails = page.getByRole('row').locator('td:nth-child(3)');

	const nameHeader = page.getByRole('columnheader', { name: /^Name/ });
	await nameHeader.getByRole('button').click();
	await expect(nameHeader).toHaveAttribute('aria-sort', 'ascending');
	await expect(names).toHaveText([`${token} Alpha`, `${token} Bravo`, `${token} Charlie`]);

	await nameHeader.getByRole('button').click();
	await expect(nameHeader).toHaveAttribute('aria-sort', 'descending');
	await expect(names).toHaveText([`${token} Charlie`, `${token} Bravo`, `${token} Alpha`]);

	const emailHeader = page.getByRole('columnheader', { name: /^Email/ });
	await emailHeader.getByRole('button').click();
	await expect(emailHeader).toHaveAttribute('aria-sort', 'ascending');
	await expect(nameHeader).toHaveAttribute('aria-sort', 'none');
	await expect(emails).toHaveText([
		`a.${token}@example.com`,
		`b.${token}@example.com`,
		`c.${token}@example.com`
	]);
});

test('page through the result list', async ({ page, users, token }) => {
	for (let i = 1; i <= 7; i++) {
		await users.create(`${token} User ${String(i).padStart(2, '0')}`);
	}

	await open(page, `/users?name=${token}&sort=name`);
	await page.getByLabel('Per page').selectOption('5');

	const pagination = page.getByRole('navigation', { name: 'Pagination' });
	const dataRows = page.locator('tbody tr');

	await expect(page.getByText('7 user(s) found')).toBeVisible();
	await expect(pagination).toContainText('Page 1 / 2');
	await expect(dataRows).toHaveCount(5);
	await expect(pagination.getByRole('button', { name: 'Prev' })).toBeDisabled();

	await pagination.getByRole('button', { name: 'Next' }).click();
	await expect(pagination).toContainText('Page 2 / 2');
	await expect(dataRows).toHaveCount(2);
	await expect(dataRows.first()).toContainText(`${token} User 06`);
	await expect(pagination.getByRole('button', { name: 'Next' })).toBeDisabled();

	await pagination.getByRole('button', { name: '1', exact: true }).click();
	await expect(pagination).toContainText('Page 1 / 2');
	await expect(dataRows.first()).toContainText(`${token} User 01`);
});

test('the form validates input before calling the API', async ({ page }) => {
	await open(page, '/users/new');

	await page.getByRole('button', { name: 'Register' }).click();
	await expect(page.getByRole('alert')).toHaveText('Name is required.');

	await page.getByLabel('Name').fill('Someone');
	await page.getByLabel('Email').fill('not-an-email');
	await page.getByRole('button', { name: 'Register' }).click();
	await expect(page.getByRole('alert')).toHaveText('Email is not a valid address.');
	await expect(page).toHaveURL(/\/users\/new$/);
});

test('an unknown user ID shows a 404 page', async ({ page }) => {
	const res = await open(page, '/users/does-not-exist');
	expect(res?.status()).toBe(404);
	await expect(page.getByText('User does-not-exist was not found')).toBeVisible();
});

test('IDs are sorted in numeric order', async ({ page }) => {
	await open(page, '/users?sort=id&perPage=50');
	const ids = (await page.locator('tbody tr td:first-child').allTextContents()).map(Number);
	expect(ids.length).toBeGreaterThan(10);
	expect(ids).toEqual([...ids].sort((a, b) => a - b));

	await page.getByRole('columnheader', { name: /^ID/ }).getByRole('button').click();
	await expect(page).toHaveURL(/sort=-id/);
	const desc = (await page.locator('tbody tr td:first-child').allTextContents()).map(Number);
	expect(desc).toEqual([...desc].sort((a, b) => b - a));
});

test('a seeded user can be found by ID', async ({ page }) => {
	await open(page, '/users?id=2');
	await expect(page.getByText('1 user(s) found')).toBeVisible();
	await expect(page.locator('tbody tr td:first-child')).toHaveText(['2']);
});
