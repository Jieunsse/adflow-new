import { expect, test } from "@playwright/test";
import { enterDemo } from "./demo-login";

test.beforeEach(async ({ page }) => enterDemo(page));

test("/app shows the menu groups and all nine menu items", async ({ page }) => {
  await page.goto("/app");

  const nav = page.getByRole("navigation", { name: "주 메뉴" });
  const groups = nav.locator(":scope > section");
  const expectedGroups = [
    { label: "업무", items: ["오늘 할 일", "광고 실험", "광고 승인 대기", "광고 노하우"] },
    { label: "성과", items: ["성과 리포트", "이번 달 광고 계획", "성과 목표"] },
    { label: "운영", items: ["브랜드 정보", "고객사 관리"] },
  ];
  await expect(groups).toHaveCount(expectedGroups.length);
  for (const [index, group] of expectedGroups.entries()) {
    const section = groups.nth(index);
    await expect(section.getByRole("heading", { name: group.label })).toBeVisible();
    const links = section.getByRole("link");
    await expect(links).toHaveCount(group.items.length);
    for (const [itemIndex, item] of group.items.entries()) {
      await expect(links.nth(itemIndex)).toBeVisible();
      await expect(links.nth(itemIndex).locator("span.flex-1")).toHaveText(item);
    }
  }
  await expect(nav.locator('[aria-current="page"]')).toHaveCount(1);
  await expect(nav.getByRole("link", { name: "오늘 할 일" })).toHaveAttribute("aria-current", "page");
});

test("the experiments menu opens its coming soon page", async ({ page }) => {
  await page.goto("/app");
  await page.getByRole("link", { name: "광고 실험" }).click();

  await expect(page).toHaveURL("/app/experiments");
  const nav = page.getByRole("navigation", { name: "주 메뉴" });
  await expect(nav).toBeVisible();
  await expect(page.getByRole("heading", { name: "광고 실험", level: 1 })).toBeVisible();
  await expect(page.getByText("준비 중이에요")).toBeVisible();
  await expect(nav.getByRole("link", { name: "광고 실험" })).toHaveAttribute("aria-current", "page");
});

test("/app is excluded from search indexing", async ({ page }) => {
  await page.goto("/app");
  await expect(page.locator('meta[name="robots"]')).toHaveAttribute("content", "noindex, nofollow");
});
