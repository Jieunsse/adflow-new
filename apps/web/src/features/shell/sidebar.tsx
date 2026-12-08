"use client";

import Link from "next/link";
import { usePathname, useSearchParams } from "next/navigation";
import { useState } from "react";
import { activeMenuHref, MENU_GROUPS } from "./menu";
import { useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api";
import { fetchCurrentMember } from "./app-session";
import { assigneeLabel, brandInitial, selectBrand, type BrandOption } from "./brand-selection";
import { saveSelectedBrand, useSelectedBrandId } from "./selected-brand";
import {
  CalendarIcon,
  ChartIcon,
  CheckCircleIcon,
  CheckIcon,
  ChevronDownIcon,
  FlaskIcon,
  InfoIcon,
  LightbulbIcon,
  MoonIcon,
  SettingsIcon,
  SunIcon,
  TargetIcon,
  UsersIcon,
} from "./icons";

const menuIcons = [
  CheckIcon,
  FlaskIcon,
  CheckCircleIcon,
  LightbulbIcon,
  ChartIcon,
  CalendarIcon,
  TargetIcon,
  InfoIcon,
  UsersIcon,
];
export const roleLabel = (role: string) => ({ TEAM_LEAD: "팀장", PUBLISHER: "게재 담당", REVIEWER: "검토 담당" }[role] ?? "");

export function Sidebar() {
  const me = useQuery({ queryKey: ["me"], queryFn: fetchCurrentMember });
  const brandQuery = useQuery({ queryKey: ["brands"], queryFn: async () => {
    const result = await api.GET("/api/brands");
    if (!result.response.ok || !result.data) throw new Error("브랜드를 불러오지 못했어요");
    return result.data;
  } });
  const pathname = usePathname();
  const searchParams = useSearchParams();
  const search = searchParams.toString() ? `?${searchParams.toString()}` : "";
  const brands = (brandQuery.data ?? []) as BrandOption[];
  const selectedId = useSelectedBrandId(brands, pathname, search);
  const allAllowed = selectBrand(brands, "all", pathname, search) === "all";
  const [brandMenuOpen, setBrandMenuOpen] = useState(false);
  const selected = brands.find((brand) => brand.id === selectedId);
  const assigned = brands.filter((brand) => brand.mine);
  const unassigned = brands.filter((brand) => !brand.mine);
  const select = (id: string) => {
    saveSelectedBrand(id);
    setBrandMenuOpen(false);
  };
  const selectedHref = activeMenuHref(pathname);
  let iconIndex = 0;

  return (
    <aside className="relative sticky top-0 flex h-screen w-[240px] shrink-0 flex-col gap-[var(--space-1)] border-r border-line-subtle bg-bg-surface px-[10px] pt-5 pb-4">
      <div className="flex items-center gap-2 px-3 pt-1 pb-5">
        <span className="size-5 rounded-xs bg-neutral-900" />
        <span className="text-[18px] leading-[28px] font-bold text-fg-strong">AdFlow</span>
      </div>
      {brandQuery.isPending ? <p role="status">브랜드를 불러오고 있어요</p> : brandQuery.isError ? <p role="alert">브랜드를 불러오지 못했어요. <button type="button" onClick={() => brandQuery.refetch()}>다시 시도</button></p> : <button type="button" aria-expanded={brandMenuOpen} onClick={() => setBrandMenuOpen(!brandMenuOpen)} className="flex h-14 w-full items-center gap-2 rounded-sm border border-line-default px-3 py-2 text-left">
        <span className="flex size-7 shrink-0 items-center justify-center rounded-sm bg-neutral-900 text-[12px] leading-4 font-medium text-fg-on-primary">{selectedId === "all" ? <svg aria-hidden="true" width="16" height="16" viewBox="0 0 16 16" fill="currentColor"><rect x="1" y="1" width="6" height="6" rx="1" /><rect x="9" y="1" width="6" height="6" rx="1" /><rect x="1" y="9" width="6" height="6" rx="1" /><rect x="9" y="9" width="6" height="6" rx="1" /></svg> : brandInitial(selected?.name ?? "")}</span>
        <span className="min-w-0 flex-1">
          <span className="block truncate text-[14px] leading-5 font-medium text-fg-strong">{selectedId === "all" ? "내 담당 브랜드 전체" : selected?.name ?? "브랜드가 없어요"}</span>
          <span className="block truncate text-[12px] leading-[18px] text-fg-muted">{selectedId === "all" ? `${assigned.length}곳` : selected ? assigneeLabel(selected.assignees) : ""}</span>
        </span>
        <ChevronDownIcon className="shrink-0 text-fg-muted" />
      </button>}
      {brandMenuOpen && !brandQuery.isError && !brandQuery.isFetching && <div className="absolute left-[10px] top-[108px] z-20 w-[220px] rounded-sm border border-line-default bg-bg-surface py-2 shadow-lg">
        <button type="button" disabled={!allAllowed} onClick={() => select("all")} className="flex w-full items-center gap-2 px-3 py-2 text-left enabled:hover:bg-bg-subtle disabled:cursor-not-allowed disabled:text-fg-muted">
          <span className="flex size-7 items-center justify-center"><svg aria-hidden="true" width="16" height="16" viewBox="0 0 16 16" fill="currentColor"><rect x="1" y="1" width="6" height="6" rx="1" /><rect x="9" y="1" width="6" height="6" rx="1" /><rect x="1" y="9" width="6" height="6" rx="1" /><rect x="9" y="9" width="6" height="6" rx="1" /></svg></span><span><span className="block text-[14px] font-medium">내 담당 브랜드 전체</span><span className="block text-[12px] text-fg-muted">{assigned.length}곳</span></span>
        </button>
        {[["내 담당", assigned], ["다른 브랜드", unassigned]].map(([label, items]) => <section key={label as string}>
          <h2 className="px-3 pt-3 pb-1 text-[12px] font-medium text-fg-muted">{label as string}</h2>
          {(items as BrandOption[]).map((brand) => <button key={brand.id} type="button" onClick={() => select(brand.id)} className="flex w-full items-center gap-2 px-3 py-2 text-left hover:bg-bg-subtle">
            <span className="flex size-7 items-center justify-center rounded-sm bg-neutral-900 text-[12px] text-fg-on-primary">{brandInitial(brand.name)}</span><span className="min-w-0 flex-1"><span className="block truncate text-[14px] font-medium">{brand.name}</span><span className="block truncate text-[12px] text-fg-muted">{assigneeLabel(brand.assignees)}</span></span>
          </button>)}
        </section>)}
      </div>}
      <div className="h-4 shrink-0" />
      <nav aria-label="주 메뉴" className="flex flex-1 flex-col gap-[var(--space-1)]">
        {MENU_GROUPS.map((group, groupIndex) => (
          <section key={group.label} className={`flex flex-col gap-[2px] py-3 ${groupIndex > 0 ? "border-t border-line-subtle" : ""}`}>
            <h2 className="px-3 pb-[6px] text-[12px] leading-4 font-medium tracking-[0.48px] text-fg-muted">{group.label}</h2>
            <div className="flex flex-col gap-[2px]">
              {group.items.map((item) => {
                const Icon = menuIcons[iconIndex++];
                const selected = selectedHref === item.href;
                return (
                  <Link
                    key={item.href}
                    href={item.href}
                    aria-current={selected ? "page" : undefined}
                    className={`flex h-9 w-full items-center gap-2 rounded-sm px-3 py-2 text-[14px] leading-5 font-medium ${selected ? "bg-primary-soft text-primary-default" : "text-fg-default"}`}
                  >
                    <Icon className="shrink-0" />
                    <span className="flex-1">{item.label}</span>
                  </Link>
                );
              })}
            </div>
          </section>
        ))}
      </nav>
      <div className="flex shrink-0 items-center pb-2 pl-3 pr-1">
        <span className="flex-1 text-[12px] leading-4 font-medium text-fg-muted">화면 모드</span>
        <div className="flex items-center gap-[2px] rounded-sm border border-line-default p-[2px]">
          <button type="button" aria-label="밝은 화면" className="flex size-8 items-center justify-center rounded-sm border border-line-strong bg-bg-surface"><SunIcon /></button>
          <button type="button" aria-label="어두운 화면" className="flex size-8 items-center justify-center rounded-sm"><MoonIcon className="text-fg-muted" /></button>
        </div>
      </div>
      <div className="flex shrink-0 items-center gap-[10px] border-t border-line-subtle pt-3 pl-3 pr-1">
        <span className="flex size-8 shrink-0 items-center justify-center rounded-pill border border-line-default bg-bg-surface text-[14px] leading-5 font-medium">{me.data?.name?.slice(0, 1)}</span>
        <span className="min-w-0 flex-1">
          <span className="block text-[14px] leading-5 font-medium text-fg-strong">{me.data?.name}</span>
          <span className="block text-[12px] leading-[18px] text-fg-muted">{me.data?.role && roleLabel(me.data.role)}</span>
        </span>
        <button type="button" aria-label="설정" className="flex size-8 shrink-0 items-center justify-center rounded-sm"><SettingsIcon /></button>
      </div>
    </aside>
  );
}
