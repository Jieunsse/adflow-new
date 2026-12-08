export type MenuItem = { label: string; href: string };
export type MenuGroup = { label: string; items: MenuItem[] };

export const MENU_GROUPS: MenuGroup[] = [
  {
    label: "업무",
    items: [
      { label: "오늘 할 일", href: "/app" },
      { label: "광고 실험", href: "/app/experiments" },
      { label: "광고 승인 대기", href: "/app/approvals" },
      { label: "광고 노하우", href: "/app/learnings" },
    ],
  },
  {
    label: "성과",
    items: [
      { label: "성과 리포트", href: "/app/reports" },
      { label: "이번 달 광고 계획", href: "/app/plans" },
      { label: "성과 목표", href: "/app/goals" },
    ],
  },
  {
    label: "운영",
    items: [
      { label: "브랜드 정보", href: "/app/brands" },
      { label: "고객사 관리", href: "/app/clients" },
    ],
  },
];

/** 현재 주소에서 선택할 메뉴의 href. 없으면 null. */
export function activeMenuHref(pathname: string): string | null {
  const path = pathname.endsWith("/") ? pathname.slice(0, -1) : pathname;

  for (const { items } of MENU_GROUPS) {
    for (const { href } of items) {
      if (
        path === href ||
        (href !== "/app" && path.startsWith(`${href}/`))
      ) {
        return href;
      }
    }
  }

  return null;
}
