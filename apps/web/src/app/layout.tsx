import type { Metadata } from "next";
import { Geist_Mono, Noto_Sans_KR } from "next/font/google";
import { Analytics } from "./analytics";
import { Providers } from "./providers";
import { SITE_URL } from "@/lib/site";
import "./globals.css";

const notoSansKr = Noto_Sans_KR({
  weight: ["400", "500", "700"],
  variable: "--font-noto-sans-kr",
  preload: false,
});
const geistMono = Geist_Mono({
  weight: ["400", "500"],
  variable: "--font-geist-mono",
  subsets: ["latin"],
});

const description = "Meta 광고를 가설 단위로 돌리고, 결과에서 배운 것을 쌓아 다음 광고를 더 잘 만들게 돕는 도구예요.";

export const metadata: Metadata = {
  metadataBase: new URL(SITE_URL),
  title: { default: "AdFlow", template: "%s | AdFlow" },
  description,
  openGraph: { type: "website", siteName: "AdFlow", locale: "ko_KR", title: "AdFlow", description },
  verification: {
    google: process.env.NEXT_PUBLIC_GOOGLE_SITE_VERIFICATION,
    other: process.env.NEXT_PUBLIC_NAVER_SITE_VERIFICATION
      ? { "naver-site-verification": process.env.NEXT_PUBLIC_NAVER_SITE_VERIFICATION }
      : undefined,
  },
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="ko" className={`${notoSansKr.variable} ${geistMono.variable}`}>
      <body>
        <Providers>{children}</Providers>
        <Analytics />
      </body>
    </html>
  );
}
