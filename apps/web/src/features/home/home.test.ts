import { expect, test } from "vitest";
import { budgetBarRatio, budgetLevel, canJudge, formatDayTitle, formatDelta, formatLastWeek, formatWon, judgementProgress, sortByProgress } from "./home";

test("소재 노출 합계로 진행률을 계산한다", () => {
  expect(judgementProgress([{ impressions: 3_100 }, { impressions: 3_100 }], 5_000)).toBe(0.62);
  expect(judgementProgress([{ impressions: 7_000 }, { impressions: 5_000 }], 5_000)).toBe(1);
  expect(judgementProgress([{ impressions: 3_100 }, { impressions: 3_100 }], 0)).toBe(0);
});

test("모든 소재가 최소 노출을 채웠을 때만 판정할 수 있다", () => {
  expect(canJudge([{ impressions: 5_000 }, { impressions: 5_000 }], 5_000)).toBe(true);
  expect(canJudge([{ impressions: 4_999 }, { impressions: 5_000 }], 5_000)).toBe(false);
  expect(canJudge([{ impressions: 9_000 }, { impressions: 1_000 }], 5_000)).toBe(false);
});

test("진행률이 높은 순으로 정렬하고 같은 값은 원래 순서를 지킨다", () => {
  const items = [{ name: "62%", progress: 0.62 }, { name: "100%", progress: 1 }, { name: "38%", progress: 0.38 }, { name: "tie", progress: 1 }];
  expect(sortByProgress(items, (item) => item.progress).map((item) => item.name)).toEqual(["100%", "tie", "62%", "38%"]);
  expect(items.map((item) => item.name)).toEqual(["62%", "100%", "38%", "tie"]);
});

test("예산 사용률에 따라 상태를 정하고 막대는 100%에서 멈춘다", () => {
  expect(budgetLevel(800, 1_000)).toBe("normal");
  expect(budgetLevel(801, 1_000)).toBe("waiting");
  expect(budgetLevel(999, 1_000)).toBe("waiting");
  expect(budgetLevel(1_000, 1_000)).toBe("over");
  expect(budgetLevel(1_200, 1_000)).toBe("over");
  expect(budgetBarRatio(1_200, 1_000)).toBe(1);
});

test("금액·변화·날짜를 화면 표기 규칙에 맞게 쓴다", () => {
  expect(formatWon(920_000)).toBe("920,000원");
  expect(formatDelta(0.6, "%p")).toBe("+0.6%p");
  expect(formatDelta(-1.2, "%p")).toBe("-1.2%p");
  expect(formatDelta(0, "%p")).toBe("0%p");
  expect(formatDelta(0, "원")).toBe("0원");
  expect(formatDelta(3, "건")).toBe("+3건");
  expect(formatDayTitle(new Date(2025, 10, 11))).toBe("11월 11일 화요일");
  expect(formatLastWeek(new Date(2025, 10, 11))).toBe("11월 4일 ~ 11월 10일");
});
