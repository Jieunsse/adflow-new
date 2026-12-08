import { describe, expect, it } from "vitest";
import { notificationTime } from "./notification-time";

describe("notificationTime", () => {
  const now = new Date("2025-11-11T14:00:00+09:00");

  it.each([
    ["2025-11-11T13:59:30+09:00", "방금"],
    ["2025-11-11T13:50:00+09:00", "10분 전"],
    ["2025-11-11T13:01:00+09:00", "59분 전"],
    ["2025-11-11T13:00:00+09:00", "1시간 전"],
    ["2025-11-10T15:00:00+09:00", "어제"],
    ["2025-11-10T09:00:00+09:00", "어제"],
    ["2025-11-09T14:00:00+09:00", "11월 9일"],
  ])("%s → %s", (createdAt, expected) => {
    expect(notificationTime(createdAt, now)).toBe(expected);
  });
});
