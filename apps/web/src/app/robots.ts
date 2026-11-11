import type { MetadataRoute } from "next";
import { SITE_URL } from "@/lib/site";

// 정적 내보내기는 이 값이 있어야 빌드할 때 파일로 만든다.
export const dynamic = "force-static";

export default function robots(): MetadataRoute.Robots {
  return {
    rules: { userAgent: "*", allow: "/", disallow: "/app/" },
    sitemap: `${SITE_URL}/sitemap.xml`,
  };
}
