# AdFlow

Meta 광고를 가설 단위로 돌리고, 결과에서 배운 것을 쌓아 다음 광고를 더 잘 만들게 돕는 도구예요.
기획·설계는 [`docs/`](./docs)에 있어요.

| 폴더 | 내용 |
|---|---|
| `apps/web` | Next.js 16. 화면만 맡고, 정적 파일로 내보내 Cloudflare Pages에 배포해요 |
| `apps/api` | Spring Boot 4.1 · Java 21. 도메인·외부 연동·작업 처리를 전부 맡아요 |
| `packages/contracts` | Spring이 만든 OpenAPI 문서와 거기서 생성한 TS 타입이에요 |

## 로컬에서 띄우기

필요한 것: JDK 21, Node 24, pnpm 10, Docker.

```bash
pnpm install
```

```bash
docker compose up -d postgres
```

```bash
cd apps/api && ./gradlew bootRun
```

```bash
pnpm dev
```

http://localhost:3000 에서 「API 연결: UP」이 보이면 웹 → Spring 연결까지 된 거예요.
개발 서버는 `/api/*` 요청을 `localhost:8080`으로 넘겨요.

## 자주 쓰는 명령

| 명령 | 용도 |
|---|---|
| `pnpm contracts:generate` | API 계약 타입 다시 만들기 (Spring이 떠 있어야 해요) |
| `pnpm --filter web typecheck` | 웹 타입 검사 |
| `pnpm --filter web lint` | 웹 린트 |
| `pnpm --filter web test` | 웹 단위 테스트 (Vitest) |
| `pnpm --filter web e2e` | 웹 흐름 테스트 (Playwright). Docker가 필요해요(새 Postgres 컨테이너를 띄워요). 처음 한 번은 `pnpm --filter web exec playwright install chromium` |
| `pnpm build` | 웹 정적 빌드 (`apps/web/out`) |
| `cd apps/api && ./gradlew test` | API 테스트 (Docker 필요. Testcontainers로 Postgres를 띄워요) |
| `cd apps/api && ./gradlew test -PnoDocker` | Docker가 필요한 `@Tag("docker")` 테스트를 뺀 API 테스트 |

## 외부 연동은 지금 전부 목업이에요

Meta·Claude·Gemini 호출은 인터페이스 뒤에 가짜 구현만 있어요. 실제 구현으로 바꾸는 방법은 다음과 같아요.

1. 인터페이스(`meta/MetaAdsGateway`, `meta/PerformanceSource`, `creative/CopyWriter`, `creative/ImageGenerator`)를 구현하는 클래스를 같은 모듈에 만들어요.
2. 그 클래스에 `@ConditionalOnProperty(prefix = "adflow.integrations", name = "meta", havingValue = "real")`처럼 조건을 붙여요.
3. `application.yml`의 `adflow.integrations.*` 값을 `real`로 바꿔요.
