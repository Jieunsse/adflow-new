import { expect, test } from "@playwright/test";
import { enterDemo } from "./demo-login";

test.beforeEach(async ({ page }) => enterDemo(page));

test("오늘 할 일 홈에 고정된 카드와 요약이 보인다", async ({ page }) => {
  await page.goto("/app");

  await expect(page.getByRole("heading", { level: 1, name: "오늘 결정할 일이 3개 있어요" })).toBeVisible();
  const decisions = page.getByRole("region", { name: "먼저 결정할 것" });
  const decisionCards = decisions.locator("article");
  await expect(decisionCards).toHaveCount(3);
  for (const card of await decisionCards.all()) await expect(card).toBeVisible();

  const experiments = page.getByRole("region", { name: "판정이 가까운 실험" });
  const experimentRows = experiments.getByRole("listitem");
  await expect(experimentRows).toHaveCount(3);
  for (const row of await experimentRows.all()) await expect(row).toBeVisible();
  await expect(experimentRows.first()).toContainText("헤드라인에 당일 배송을 넣어요");
  await expect(experimentRows.first()).toContainText("판정할 수 있어요");

  const budgets = page.getByRole("region", { name: "이번 달 예산" });
  const budgetRows = budgets.getByRole("listitem");
  await expect(budgetRows).toHaveCount(3);
  for (const row of await budgetRows.all()) await expect(row).toBeVisible();

  const performance = page.getByRole("region", { name: "모모커피 지난 7일" });
  const metricCards = performance.locator("article");
  await expect(metricCards).toHaveCount(4);
  for (const card of await metricCards.all()) await expect(card).toBeVisible();
});
