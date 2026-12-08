import { expect, open, test, waitForApp } from '../support/fixtures';


test('register a user from the New User screen (Create)', async ({ page, users, token }) => {
	const name = `Create ${token}`;
	const email = `create.${token}@example.com`;

	await open(page, '/users/new');
	await expect(page.getByRole('heading', { name: 'New User' })).toBeVisible();

	await page.getByLabel('Name').fill(name);
	await page.getByLabel('Email').fill(email);
	await page.getByRole('button', { name: 'Register' }).click();

	await expect(page).toHaveURL(/\/users\/[^/?]+\?created=1$/);
	await expect(page.getByRole('status')).toHaveText('User registered.');
	const id = (await page.getByTestId('user-id').textContent())!.trim();
	users.track(id);

	await expect(page.getByLabel('Name')).toHaveValue(name);
	await expect(page.getByLabel('Email')).toHaveValue(email);

	const res = await users.get(id);
	expect(res.status()).toBe(200);
	expect(await res.json()).toEqual({ id, name, email });
});

test('find a user by ID and by name, then open the detail (Read)', async ({
	page,
	users,
	token
}) => {
	const user = await users.create(`Read ${token}`);

	await open(page, '/users');
	await page.getByLabel('User ID').fill(user.id);
	await page.getByRole('button', { name: 'Search' }).click();
	await expect(page.getByText('1 user(s) found')).toBeVisible();
	const rows = page.getByRole('row');
	await expect(rows).toHaveCount(2); // header + 1 result
	await expect(rows.nth(1)).toContainText(user.name);

	await page.getByRole('button', { name: 'Clear' }).click();
	await page.getByLabel('User Name').fill(token.toUpperCase());
	await page.getByRole('button', { name: 'Search' }).click();
	await expect(page).toHaveURL(new RegExp(`name=${token.toUpperCase()}`));
	await expect(rows.nth(1)).toContainText(user.email);

	await page.getByRole('link', { name: `Detail of ${user.name}` }).click();
	await expect(page).toHaveURL(`/users/${user.id}`);
	await expect(page.getByRole('heading', { name: 'User Detail' })).toBeVisible();
	await expect(page.getByTestId('user-id')).toHaveText(user.id);
	await expect(page.getByLabel('Name')).toHaveValue(user.name);
});

test('update a user on the detail screen (Update)', async ({ page, users, token }) => {
	const user = await users.create(`Before ${token}`);
	const newName = `After ${token}`;
	const newEmail = `after.${token}@example.com`;

	await open(page, `/users/${user.id}`);
	await page.getByLabel('Name').fill(newName);
	await page.getByLabel('Email').fill(newEmail);
	await page.getByRole('button', { name: 'Update' }).click();
	await expect(page.getByRole('status')).toHaveText('User updated.');

	await page.reload();
	await waitForApp(page);
	await expect(page.getByLabel('Name')).toHaveValue(newName);
	await expect(page.getByLabel('Email')).toHaveValue(newEmail);

	await open(page, `/users?id=${user.id}`);
	await expect(page.getByRole('row').nth(1)).toContainText(newName);
	await expect(page.getByRole('row').nth(1)).toContainText(newEmail);
});

test('delete a user on the detail screen (Delete)', async ({ page, users, token }) => {
	const user = await users.create(`Delete ${token}`);

	await open(page, `/users/${user.id}`);
	page.once('dialog', (dialog) => {
		expect(dialog.message()).toBe(`Delete user "${user.name}"?`);
		void dialog.accept();
	});
	await page.getByRole('button', { name: 'Delete' }).click();

	await expect(page).toHaveURL(/\/users$/);
	await page.getByLabel('User ID').fill(user.id);
	await page.getByRole('button', { name: 'Search' }).click();
	await expect(page.getByText('No users match the search conditions.')).toBeVisible();
	expect((await users.get(user.id)).status()).toBe(404);
});

test('cancelling the delete dialog keeps the user', async ({ page, users, token }) => {
	const user = await users.create(`Keep ${token}`);

	await open(page, `/users/${user.id}`);
	page.once('dialog', (dialog) => void dialog.dismiss());
	await page.getByRole('button', { name: 'Delete' }).click();

	await expect(page).toHaveURL(`/users/${user.id}`);
	expect((await users.get(user.id)).status()).toBe(200);
});
