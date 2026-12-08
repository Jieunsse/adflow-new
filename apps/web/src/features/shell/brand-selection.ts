export type BrandOption = {
  id: string;
  name: string;
  clientName: string;
  budgetCap: number | null;
  assignees: { id: string; name: string }[];
  mine: boolean;
};

export const brandInitial = (name: string) => name.slice(0, 1);
export const assigneeLabel = (assignees: BrandOption["assignees"]) =>
  assignees.length === 0 ? "담당 없음" : `담당 ${assignees[0].name}${assignees.length > 1 ? ` 외 ${assignees.length - 1}명` : ""}`;

export function selectBrand(brands: BrandOption[], stored: string | null | (() => string | null), pathname: string, search = "") {
  let value: string | null;
  try { value = typeof stored === "function" ? stored() : stored; } catch { value = null; }
  if (value === "all") return ["/app", "/app/approvals", "/app/approvals/detail"].includes(pathname) || (pathname === "/app/clients" && search === "?tab=time") ? "all" : brands.find((brand) => brand.mine)?.id ?? brands[0]?.id ?? null;
  return brands.some((brand) => brand.id === value) ? value : brands.find((brand) => brand.mine)?.id ?? brands[0]?.id ?? null;
}
