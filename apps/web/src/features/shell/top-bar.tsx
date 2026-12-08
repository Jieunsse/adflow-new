"use client";

import { usePathname } from "next/navigation";
import { activeMenuHref, MENU_GROUPS } from "./menu";
import { BellIcon, ClockIcon } from "./icons";
import { useState } from "react";
import { NotificationPanel } from "./notification-panel";

export function TopBar() {
  const [notificationsOpen, setNotificationsOpen] = useState(false);
  const pathname = usePathname();
  const activeHref = activeMenuHref(pathname);
  const title = MENU_GROUPS.flatMap((group) => group.items).find((item) => item.href === activeHref)?.label;

  return (
    <header className="relative flex h-16 shrink-0 items-center gap-2 border-b border-line-subtle bg-bg-surface px-8">
      <span className="flex-1 text-[14px] leading-5 font-medium text-fg-muted">{title}</span>
      <button type="button" className="flex items-center gap-1 rounded-sm border border-line-strong bg-bg-surface px-3 py-2 text-[12px] leading-4 font-medium text-fg-default">
        <ClockIcon />
        작업 시간 기록
      </button>
      <button type="button" aria-label="알림" aria-expanded={notificationsOpen} onClick={() => setNotificationsOpen(!notificationsOpen)} className="flex size-11 items-center justify-center rounded-sm"><BellIcon className="text-fg-muted" /></button>
      {notificationsOpen && <NotificationPanel />}
    </header>
  );
}
