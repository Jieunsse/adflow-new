import type { Metadata } from "next";

// /app 아래는 로그인 뒤 화면이다. robots.txt 로도 막지만, 외부 링크로 들어온 검색 로봇도 색인하지 않게 한다.
export const metadata: Metadata = {
  robots: { index: false, follow: false },
};

export default function AppLayout({ children }: LayoutProps<"/app">) {
  return children;
}
