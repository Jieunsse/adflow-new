import { defineConfig } from "vitest/config";

// 단위·컴포넌트 테스트만 돈다. 브라우저·서버가 필요한 흐름은 e2e/(Playwright)에 둔다.
export default defineConfig({
  resolve: { tsconfigPaths: true },
  test: {
    environment: "jsdom",
    include: ["src/**/*.test.{ts,tsx}"],
  },
});
