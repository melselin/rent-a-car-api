import { expect, test } from "@playwright/test";

const day = (fromToday) => new Date(Date.now() + fromToday * 86400000).toLocaleDateString("sv");

async function search(page, from, to) {
  await page.goto("/#/home");
  await page.getByLabel("Start date").fill(from);
  await page.getByLabel("End date").fill(to);
  await page.getByRole("button", { name: "Find Car" }).click();
}

test("a new customer rents a car, and cancels it", async ({ page }) => {
  const problems = [];
  page.on("pageerror", (error) => problems.push(error.message));

  await search(page, day(20), day(22));
  await expect(page).toHaveURL(/rentable-cars/);
  const egea = page.locator(".car__item", { hasText: "Egea" });
  await egea.getByRole("link", { name: "Rent" }).click();

  await page.getByRole("button", { name: "Sign in to rent" }).click();
  await page.getByRole("button", { name: "I have no account yet" }).click();
  await page.getByLabel("First name").fill("Anna");
  await page.getByLabel("Last name").fill("Weber");
  await page.getByLabel("Date of birth").fill("1995-04-12");
  await page.getByLabel("E-mail").fill(`anna${Date.now()}@example.com`);
  await page.getByLabel("Password").fill("a-long-password");
  await page.getByRole("button", { name: "Create an account" }).click();

  await page.getByRole("button", { name: "Rent now" }).click();
  await expect(page).toHaveURL(/order-complete/);
  await expect(page.getByText("€96.00")).toBeVisible(); // three days at 32

  // the car is gone from the same dates
  await search(page, day(20), day(22));
  await expect(page.locator(".car__item").first()).toBeVisible();
  await expect(egea).toHaveCount(0);

  // cancelled, it is free again
  await page.goto("/#/rentals");
  await page.getByRole("button", { name: "Cancel" }).click();
  await expect(page.getByText("Cancelled")).toBeVisible();
  await search(page, day(20), day(22));
  await expect(egea).toHaveCount(1);

  expect(problems).toEqual([]);
});

test("dates that make no sense never reach the server", async ({ page }) => {
  await search(page, day(5), day(3));
  await expect(page.getByText("The end is before the start.")).toBeVisible();
  await expect(page).toHaveURL(/home/);
});
