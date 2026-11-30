"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { activeMenuHref, MENU_GROUPS } from "./menu";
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
const menuCounts: Record<string, string> = { 광고승인대기: "2", 광고노하우: "3" };

export function Sidebar() {
  const pathname = usePathname();
  const selectedHref = activeMenuHref(pathname);
  let iconIndex = 0;

  return (
    <aside className="sticky top-0 flex h-screen w-[240px] shrink-0 flex-col gap-[var(--space-1)] border-r border-line-subtle bg-bg-surface px-[10px] pt-5 pb-4">
      <div className="flex items-center gap-2 px-3 pt-1 pb-5">
        <span className="size-5 rounded-xs bg-neutral-900" />
        <span className="text-[18px] leading-[28px] font-bold text-fg-strong">AdFlow</span>
      </div>
      <button type="button" className="flex h-14 w-full items-center gap-2 rounded-sm border border-line-default px-3 py-2 text-left">
        <span className="flex size-7 shrink-0 items-center justify-center rounded-sm bg-neutral-900 text-[12px] leading-4 font-medium text-fg-on-primary">모</span>
        <span className="min-w-0 flex-1">
          <span className="block text-[14px] leading-5 font-medium text-fg-strong">모모커피</span>
          <span className="block text-[12px] leading-[18px] text-fg-muted">담당 김지은</span>
        </span>
        <ChevronDownIcon className="shrink-0 text-fg-muted" />
      </button>
      <div className="h-4 shrink-0" />
      <nav aria-label="주 메뉴" className="flex flex-1 flex-col gap-[var(--space-1)]">
        {MENU_GROUPS.map((group, groupIndex) => (
          <section key={group.label} className={`flex flex-col gap-[2px] py-3 ${groupIndex > 0 ? "border-t border-line-subtle" : ""}`}>
            <h2 className="px-3 pb-[6px] text-[12px] leading-4 font-medium tracking-[0.48px] text-fg-muted">{group.label}</h2>
            <div className="flex flex-col gap-[2px]">
              {group.items.map((item) => {
                const Icon = menuIcons[iconIndex++];
                const selected = selectedHref === item.href;
                const count = menuCounts[item.label.replaceAll(" ", "")];
                return (
                  <Link
                    key={item.href}
                    href={item.href}
                    aria-current={selected ? "page" : undefined}
                    className={`flex h-9 w-full items-center gap-2 rounded-sm px-3 py-2 text-[14px] leading-5 font-medium ${selected ? "bg-primary-soft text-primary-default" : "text-fg-default"}`}
                  >
                    <Icon className="shrink-0" />
                    <span className="flex-1">{item.label}</span>
                    {count && <span className="rounded-xs bg-neutral-50 px-1 py-[2px] text-[12px] leading-4 font-medium text-fg-default">{count}</span>}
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
        <span className="flex size-8 shrink-0 items-center justify-center rounded-pill border border-line-default bg-bg-surface text-[14px] leading-5 font-medium">김</span>
        <span className="min-w-0 flex-1">
          <span className="block text-[14px] leading-5 font-medium text-fg-strong">김지은</span>
          <span className="block text-[12px] leading-[18px] text-fg-muted">팀장</span>
        </span>
        <button type="button" aria-label="설정" className="flex size-8 shrink-0 items-center justify-center rounded-sm"><SettingsIcon /></button>
      </div>
    </aside>
  );
}
