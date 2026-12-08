import type { Page } from "@playwright/test";

export async function enterDemo(page: Page) {
  if (new URL(page.url()).pathname !== "/") await page.goto("/");
  await page.getByRole("button", { name: "데모로 둘러보기" }).click();
  await page.waitForURL("**/app");
}
