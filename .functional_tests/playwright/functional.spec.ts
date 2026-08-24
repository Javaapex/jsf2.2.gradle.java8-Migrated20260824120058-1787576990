import { test, expect } from '@playwright/test';

const baseUrl = process.env.BASE_URL || 'http://127.0.0.1:54170';

test.describe('JSF 2.2 Compatibility UI Tests', () => {
  test('welcome page loads with correct title and heading', async ({ page }) => {
    const response = await page.goto(`${baseUrl}/welcome.xhtml`);
    await expect(response?.status()).toBeLessThan(400);
    await expect(page).toHaveTitle('JSF 2.2 Compatibility Test');
    await expect(page.locator('h1')).toHaveText('JSF 2.2 Compatibility Test');
  });

  test('form elements are visible and correctly labeled', async ({ page }) => {
    await page.goto(`${baseUrl}/welcome.xhtml`);
    const label = page.locator('label[for="name"]');
    await expect(label).toHaveText('Enter Name:');
    await expect(page.locator('#name')).toBeVisible();
    await expect(page.locator('#sayHello')).toBeVisible();
  });

  test('submitting a name displays greeting message containing the name', async ({ page }) => {
    await page.goto(`${baseUrl}/welcome.xhtml`);
    await page.fill('#name', 'Alice');
    await Promise.all([
      page.waitForResponse((resp) => resp.url().includes('/welcome.xhtml') && resp.request().method() === 'POST'),
      page.click('#sayHello')
    ]);
    const message = page.locator('#message');
    await expect(message).toContainText('Alice');
  });

  test('submitting an empty name results in an empty message', async ({ page }) => {
    await page.goto(`${baseUrl}/welcome.xhtml`);
    await page.fill('#name', '');
    await Promise.all([
      page.waitForResponse((resp) => resp.url().includes('/welcome.xhtml') && resp.request().method() === 'POST'),
      page.click('#sayHello')
    ]);
    const message = page.locator('#message');
    await expect(message).toHaveText('');
  });

  test('FacesServlet handles POST submission without server error', async ({ page }) => {
    await page.goto(`${baseUrl}/welcome.xhtml`);
    await page.fill('#name', 'Bob');
    const [response] = await Promise.all([
      page.waitForResponse((resp) => resp.url().includes('/welcome.xhtml') && resp.request().method() === 'POST'),
      page.click('#sayHello')
    ]);
    await expect(response.status()).toBeLessThan(400);
    const message = page.locator('#message');
    await expect(message).toContainText('Bob');
  });

  test('direct .xhtml request returns a successful response', async ({ page }) => {
    const response = await page.goto(`${baseUrl}/welcome.xhtml`);
    await expect(response?.status()).toBeLessThan(400);
  });
});