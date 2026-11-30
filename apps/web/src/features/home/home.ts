export type Variant = { impressions: number };
export type BudgetLevel = "normal" | "waiting" | "over";

export function judgementProgress(variants: Variant[], minImpressions: number): number {
  if (minImpressions === 0 || variants.length === 0) return 0;
  return Math.max(0, Math.min(variants.reduce((total, variant) => total + variant.impressions, 0) / (variants.length * minImpressions), 1));
}

export function canJudge(variants: Variant[], minImpressions: number): boolean {
  return variants.length > 0 && variants.every((variant) => variant.impressions >= minImpressions);
}

export function sortByProgress<T>(items: T[], progress: (item: T) => number): T[] {
  return items.map((item, index) => ({ item, index })).sort((a, b) => progress(b.item) - progress(a.item) || a.index - b.index).map(({ item }) => item);
}

export function budgetLevel(spent: number, budgetCap: number): BudgetLevel {
  const ratio = budgetCap === 0 ? (spent > 0 ? Infinity : 0) : spent / budgetCap;
  return ratio >= 1 ? "over" : ratio > 0.8 ? "waiting" : "normal";
}

export function budgetBarRatio(spent: number, budgetCap: number): number {
  return budgetCap === 0 ? (spent > 0 ? 1 : 0) : Math.max(0, Math.min(spent / budgetCap, 1));
}

export function formatWon(value: number): string {
  return `${value.toLocaleString("ko-KR")}원`;
}

export function formatDelta(value: number, unit: "%p" | "원" | "건"): string {
  if (value === 0) return `0${unit}`;
  const amount = unit === "%p" ? Math.abs(value).toFixed(1) : Math.abs(value).toLocaleString("ko-KR");
  return `${value > 0 ? "+" : value < 0 ? "-" : ""}${amount}${unit}`;
}

export function formatDayTitle(date: Date): string {
  const days = ["일요일", "월요일", "화요일", "수요일", "목요일", "금요일", "토요일"];
  return `${date.getMonth() + 1}월 ${date.getDate()}일 ${days[date.getDay()]}`;
}

export function formatLastWeek(baseDate: Date): string {
  const start = new Date(baseDate.getFullYear(), baseDate.getMonth(), baseDate.getDate() - 7);
  const end = new Date(baseDate.getFullYear(), baseDate.getMonth(), baseDate.getDate() - 1);
  return `${start.getMonth() + 1}월 ${start.getDate()}일 ~ ${end.getMonth() + 1}월 ${end.getDate()}일`;
}
