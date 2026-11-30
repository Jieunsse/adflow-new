import type { NextConfig } from "next";

const isDev = process.env.NODE_ENV === "development";

// 배포는 정적 파일만 내보낸다(Cloudflare Pages). 정적 내보내기는 rewrites 를 지원하지 않으므로,
// 개발 서버에서만 /api/* 를 Spring 으로 넘긴다. 배포 환경에서는 functions/api/[[path]].ts 가 같은 일을 한다.
const nextConfig: NextConfig = {
  ...(isDev
    ? {
        async rewrites() {
          return [{ source: "/api/:path*", destination: `${process.env.API_ORIGIN ?? "http://localhost:8080"}/api/:path*` }];
        },
      }
    : { output: "export" }),
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
};

export default nextConfig;
