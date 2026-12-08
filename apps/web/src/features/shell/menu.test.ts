import { expect, test } from "vitest";
import { activeMenuHref } from "./menu";

test("주소에서 선택할 메뉴를 고른다", () => {
  expect(activeMenuHref("/app")).toBe("/app");
  expect(activeMenuHref("/app/experiments")).toBe("/app/experiments");
  expect(activeMenuHref("/app/experiments/")).toBe("/app/experiments");
  expect(activeMenuHref("/app/experiments/detail")).toBe("/app/experiments");
  expect(activeMenuHref("/app/time")).toBe(null);
  expect(activeMenuHref("/app/settings")).toBe(null);
  expect(activeMenuHref("/app/approvalsx")).toBe(null);
  expect(activeMenuHref("/app/")).toBe("/app");
});
