import { describe, expect, it } from "vitest";
import { roleLabel } from "./sidebar";

describe("roleLabel", () => {
  it("maps member roles to their labels", () => {
    expect(roleLabel("TEAM_LEAD")).toBe("팀장");
    expect(roleLabel("PUBLISHER")).toBe("게재 담당");
    expect(roleLabel("REVIEWER")).toBe("검토 담당");
  });
});
