import { act } from "react";
import { createRoot } from "react-dom/client";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { saveSelectedBrand, useSelectedBrandId } from "./selected-brand";
import type { BrandOption } from "./brand-selection";

const brands = [
  { id: "mine-1", name: "모모커피", clientName: "고객사", budgetCap: null, assignees: [], mine: true },
  { id: "other-1", name: "하루공방", clientName: "고객사", budgetCap: null, assignees: [], mine: false },
] satisfies BrandOption[];
const nativeSetItem = Storage.prototype.setItem;

describe("useSelectedBrandId", () => {
  afterEach(() => vi.restoreAllMocks());
  beforeEach(() => {
    localStorage.clear();
    window.dispatchEvent(new StorageEvent("storage", { key: null }));
    saveSelectedBrand("mine-1");
  });

  function mountReaders() {
    const container = document.createElement("div");
    const root = createRoot(container);
    function Reader() { return <><span>{useSelectedBrandId(brands, "/app")}</span><span>{useSelectedBrandId(brands, "/app")}</span></>; }
    return { container, root, Reader };
  }

  it("keeps the session choice through unrelated storage events when writes fail", async () => {
    vi.spyOn(Storage.prototype, "getItem").mockReturnValue("mine-1");
    vi.spyOn(Storage.prototype, "setItem").mockImplementation(() => { throw new Error("unavailable"); });
    const { container, root, Reader } = mountReaders();
    await act(async () => { root.render(<Reader />); });
    await act(async () => { saveSelectedBrand("other-1"); });
    expect(container.textContent).toBe("other-1other-1");
    await act(async () => { window.dispatchEvent(new StorageEvent("storage", { key: "unrelated", newValue: "value" })); });
    expect(container.textContent).toBe("other-1other-1");
    await act(async () => { window.dispatchEvent(new StorageEvent("storage", { key: "adflow:selected-brand", newValue: "mine-1" })); });
    expect(container.textContent).toBe("mine-1mine-1");
    await act(async () => { saveSelectedBrand("other-1"); });
    await act(async () => { window.dispatchEvent(new StorageEvent("storage", { key: null })); });
    expect(container.textContent).toBe("mine-1mine-1");
    await act(async () => { root.unmount(); });
  });

  it("syncs same-tab subscribers and clears the memory fallback after a successful save", async () => {
    const setItem = vi.spyOn(Storage.prototype, "setItem").mockImplementation(function (this: Storage, key, value) { nativeSetItem.call(this, key, value); });
    const { container, root, Reader } = mountReaders();
    await act(async () => { root.render(<Reader />); });
    await act(async () => { saveSelectedBrand("other-1"); });
    expect(container.textContent).toBe("other-1other-1");
    expect(setItem).toHaveBeenCalledWith("adflow:selected-brand", "other-1");
    nativeSetItem.call(localStorage, "adflow:selected-brand", "mine-1");
    await act(async () => { window.dispatchEvent(new StorageEvent("storage", { key: "adflow:selected-brand", newValue: "mine-1" })); });
    expect(container.textContent).toBe("mine-1mine-1");
    await act(async () => { root.unmount(); });
  });

  it("persists the route fallback when all is disallowed and keeps it after returning", async () => {
    nativeSetItem.call(localStorage, "adflow:selected-brand", "all");
    const saved: string[] = [];
    vi.spyOn(Storage.prototype, "setItem").mockImplementation(function (this: Storage, key, value) { saved.push(value); nativeSetItem.call(this, key, value); });
    const container = document.createElement("div");
    const root = createRoot(container);
    function Reader({ pathname }: { pathname: string }) { return <span>{useSelectedBrandId(brands, pathname)}</span>; }
    await act(async () => { root.render(<Reader pathname="/app/approvals" />); });
    expect(container.textContent).toBe("all");
    await act(async () => { root.render(<Reader pathname="/app/experiments" />); });
    expect(container.textContent).toBe("mine-1");
    expect(saved).toEqual(["mine-1"]);
    await act(async () => { root.render(<Reader pathname="/app/approvals" />); });
    expect(container.textContent).toBe("mine-1");
    await act(async () => { root.unmount(); });
  });
});
