import { defineConfig, devices } from "@playwright/test";

// 웹 → Spring → Postgres 전체를 띄워서 돈다. Spring은 bootTestRun으로 매번 새 Postgres 컨테이너(Docker 필요)에 붙는다.
// 다른 작업 폴더의 서버(3000·8080)를 재사용하면 엉뚱한 코드를 테스트하게 되므로, 전용 포트로 이 체크아웃을 직접 띄운다.
// 개발 서버(rewrites)로 돌기 때문에 정적 내보내기 고유의 문제는 `pnpm build`가 따로 잡는다.
const WEB_PORT = 3100;
const API_PORT = 18080;

export default defineConfig({
  testDir: "e2e",
  use: { baseURL: `http://localhost:${WEB_PORT}` },
  projects: [{ name: "chromium", use: devices["Desktop Chrome"] }],
  webServer: [
    {
      command: `./gradlew bootTestRun --args=--server.port=${API_PORT}`,
      cwd: "../api",
      url: `http://localhost:${API_PORT}/api/actuator/health`,
      reuseExistingServer: false,
      timeout: 180_000,
    },
    {
      command: `pnpm exec next dev --port ${WEB_PORT}`,
      env: { API_ORIGIN: `http://localhost:${API_PORT}` },
      url: `http://localhost:${WEB_PORT}`,
      reuseExistingServer: false,
    },
  ],
});
