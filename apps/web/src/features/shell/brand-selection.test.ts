import { describe, expect, it } from "vitest";
import { assigneeLabel, brandInitial, selectBrand } from "./brand-selection";

const brands = [
  { id: "mine-1", name: "모모커피", clientName: "고객사", budgetCap: 1000000, assignees: [{ id: "1", name: "김지은" }], mine: true },
  { id: "other-1", name: "하루공방", clientName: "고객사", budgetCap: 1000000, assignees: [], mine: false },
];

describe("selectBrand", () => {
  it("keeps valid choices, falls back for stale values and empty lists", () => {
    expect(selectBrand(brands, "other-1", "/app/experiments")).toBe("other-1");
    expect(selectBrand(brands, "stale", "/app/experiments")).toBe("mine-1");
    expect(selectBrand(brands, null, "/app/approvals")).toBe("mine-1");
    expect(selectBrand(brands, "stale", "/app/clients")).toBe("mine-1");
    expect(selectBrand([], "stale", "/app/experiments")).toBeNull();
  });

  it("allows all brands only on the specified routes", () => {
    expect(selectBrand(brands, "all", "/app")).toBe("all");
    expect(selectBrand(brands, "all", "/app/approvals")).toBe("all");
    expect(selectBrand(brands, "all", "/app/approvals/detail")).toBe("all");
    expect(selectBrand(brands, "all", "/app/clients", "?tab=time")).toBe("all");
    expect(selectBrand(brands, "all", "/app/clients", "?tab=board")).toBe("mine-1");
    expect(selectBrand(brands, "all", "/app/clients")).toBe("mine-1");
    expect(selectBrand(brands, "all", "/app/experiments")).toBe("mine-1");
  });

  it("falls back to the first brand when the current user has no assignment", () => {
    const unassigned = brands.map((brand) => ({ ...brand, mine: false }));
    expect(selectBrand(unassigned, null, "/app/experiments")).toBe("mine-1");
  });

  it("uses a readable storage value and falls back when storage throws", () => {
    expect(selectBrand(brands, () => "other-1", "/app/experiments")).toBe("other-1");
    expect(selectBrand(brands, () => { throw new Error("unavailable"); }, "/app/experiments")).toBe("mine-1");
  });
});

describe("brand labels", () => {
  it("shows the brand initial and assignee count", () => {
    expect(brandInitial("하루공방")).toBe("하");
    expect(assigneeLabel([])).toBe("담당 없음");
    expect(assigneeLabel([{ id: "1", name: "김지은" }])).toBe("담당 김지은");
    expect(assigneeLabel([{ id: "1", name: "김지은" }, { id: "2", name: "박서준" }])).toBe("담당 김지은 외 1명");
  });
});
