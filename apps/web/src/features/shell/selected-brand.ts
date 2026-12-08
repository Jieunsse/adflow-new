"use client";

import { useEffect, useSyncExternalStore } from "react";
import { selectBrand, type BrandOption } from "./brand-selection";

let sessionSelectedId: string | null = null;
const storageKey = "adflow:selected-brand";

function readSelectedBrand() {
  if (sessionSelectedId !== null) return sessionSelectedId;
  try { return localStorage.getItem("adflow:selected-brand"); } catch { return null; }
}

export function useSelectedBrandId(brands: BrandOption[], pathname: string, search = "") {
  const storedId = useSyncExternalStore(
    (listener) => {
      const onStorage = (event: StorageEvent) => {
        if (event.key !== storageKey && event.key !== null) return;
        sessionSelectedId = null;
        listener();
      };
      window.addEventListener("storage", onStorage);
      window.addEventListener("adflow:brand-change", listener);
      return () => { window.removeEventListener("storage", onStorage); window.removeEventListener("adflow:brand-change", listener); };
    },
    readSelectedBrand,
    () => null,
  );
  const selectedId = selectBrand(brands, storedId, pathname, search);
  useEffect(() => {
    if (storedId === "all" && selectedId !== "all" && selectedId !== null) saveSelectedBrand(selectedId);
  }, [storedId, selectedId]);
  return selectedId;
}

export function saveSelectedBrand(id: string) {
  sessionSelectedId = id;
  try {
    localStorage.setItem(storageKey, id);
    sessionSelectedId = null;
  } catch { /* storage is optional */ }
  window.dispatchEvent(new Event("adflow:brand-change"));
}
