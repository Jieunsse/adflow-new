import { expect, test } from "@playwright/test";

test("첫 화면에서 웹 → API → DB 연결이 살아 있다", async ({ page }) => {
  await page.goto("/");
  await expect(page.getByText("API 연결: UP")).toBeVisible();
});
