# 설계

작성일 2026-11-10 · 상태: **확정** (2026-11-11). [01-planning.md](./01-planning.md)와 [02-core-flow.md](./02-core-flow.md)의 결정을 코드 구조로 옮긴다.

## 1. 전체 구조

```
브라우저
   │  (같은 도메인만 호출한다)
   ▼
Cloudflare Pages  ── 정적 화면 파일 (Next.js 정적 내보내기)
   │
   └ Pages Function: /api/* 요청을 그대로 넘긴다 ──▶ OCI 서버  Spring Boot + PostgreSQL
                                                         도메인·작업 처리를 전부 맡는다
                                                           │
                                                           ▼
                                             외부 연동 (Meta·Claude·Gemini·R2)
                                             1차는 전부 가짜 구현(목업)
```

- 브라우저는 `adflow.pages.dev` 주소 하나만 호출한다. Pages Function이 `/api/*` 요청을 Spring으로 넘긴다.
  그래서 로그인 쿠키가 다른 도메인 쿠키로 취급되지 않는다. 브라우저 정책에 막힐 일이 없다.
- Next.js는 정적 파일로만 내보낸다(`output: 'export'`). 서버 기능이 없으니 Next.js에 API 라우트가 생길 수 없다. 기존 버전에서 백엔드가 둘로 나뉜 원인을 구조로 막는다.
- 로컬 개발에서는 Next.js 개발 서버의 `rewrites`가 같은 역할을 한다.

### 정적 내보내기를 고른 이유

Cloudflare Pages용 Next.js 어댑터(`next-on-pages`)는 2025년 9월에 보관 처리됐다. Cloudflare는 이제 OpenNext + Workers를 권한다. Workers로 가면 주소가 `*.workers.dev`가 된다.
`*.pages.dev`로 배포하려면 정적 내보내기가 가장 단순하고 오래 가는 방법이다. 화면이 모두 로그인 뒤 대시보드라서 서버 렌더링이 필요 없다.

정적 내보내기의 제약이 하나 있다. `/experiments/[id]` 같은 동적 경로는 빌드할 때 모든 ID를 알아야 한다. 그래서 상세 화면은 `/app/experiments/detail?id=...`처럼 쿼리로 ID를 받는다.

## 1-1. 외부 연동은 목업으로 시작한다

외부 연동 4가지는 인터페이스 뒤에 두고, 1차는 가짜 구현만 만든다. 실제 구현은 나중에 같은 인터페이스로 갈아 끼운다.

| 인터페이스 | 하는 일 | 1차 가짜 구현 |
|---|---|---|
| `MetaAdsGateway` | 계정 연결, 캠페인·광고 생성, 광고 상태 조회 | 메모리 대신 DB에 가짜 Meta ID를 저장하고 바로 「게재됨」을 돌려준다 |
| `PerformanceSource` | 소재별 누적 성과 가져오기 | 성과 시뮬레이터. 소재마다 숨은 클릭률을 정해 두고 시간에 따라 숫자를 만든다 |
| `CopyWriter` | 카피 후보 생성, 다음 실험 제안, 상품 URL 정리 | 레버별 문장 틀로 그럴듯한 문장을 만든다 |
| `ImageGenerator` · `FileStore` | 이미지 생성·저장 | 미리 넣어 둔 샘플 이미지 주소를 돌려준다 |

- 어떤 구현을 쓸지는 설정값(`adflow.integrations.*=mock|real`)으로 고른다. 1차에는 `mock`만 있다.
- 로그인도 Facebook 대신 「데모로 둘러보기」와 개발용 로그인만 먼저 만든다. Facebook 로그인은 실제 Meta 연동과 함께 붙인다.

## 2. 기술 선택

| 영역 | 선택 | 이유 |
|---|---|---|
| 모노레포 | pnpm workspace | 기존 npm + lock 두 개가 섞였던 문제를 정리한다. 빌드 도구(Turborepo 등)는 필요해지면 넣는다 |
| 웹 | Next.js 16 App Router · React 19 · TypeScript strict · Tailwind 4 · shadcn/ui | 주 스택 그대로 |
| 웹 데이터 | `openapi-fetch` + TanStack Query | 정적 내보내기라 모든 데이터를 브라우저에서 불러온다. 계약에서 만든 타입으로 호출하고, 진행 상태는 몇 초마다 다시 불러온다 |
| 백엔드 | Spring Boot 4.1 · Java 21 · Gradle Kotlin DSL | 기존에 실측으로 확인한 조합 |
| 모듈 경계 | Spring Modulith | 도메인 패키지끼리 함부로 참조하면 테스트가 깨진다. 모듈 구조를 코드로 보여줄 수 있다 |
| DB | PostgreSQL 17 · Spring Data JPA · Flyway | 스키마 변경을 처음부터 파일로 남긴다 |
| 오래 걸리는 작업 | DB의 작업 테이블 + `FOR UPDATE SKIP LOCKED` | Redis 같은 별도 서버 없이 작업 큐를 만든다 |
| 계약 | springdoc → `openapi.json` → `openapi-typescript` | 기존 버전에서 잘 동작했던 방식 그대로 |
| AI | 카피: Claude / 이미지: Gemini. `RestClient`로 직접 호출 | 호출부를 인터페이스 뒤에 둬서 테스트에서 가짜로 바꾼다 |
| 이미지 저장 | Cloudflare R2 (S3 호환) | 내보내기 요금이 없다. 로컬에서는 MinIO로 대신한다 |

## 3. 백엔드 모듈

Spring Modulith 기준으로 패키지 하나가 모듈 하나다. 모듈끼리는 공개한 서비스나 이벤트로만 이야기한다.

| 모듈 | 하는 일 |
|---|---|
| `workspace` → `team` | 가입·로그인, 팀, 구성원과 역할(팀장·게재 담당·검토 담당), 고객사 기본 모델. 모듈·표 이름을 `team`으로 바꾸는 일은 백엔드 첫 티켓에서 한다 (ADR 0001) |
| `brand` | 브랜드·상품 정보. 상품 URL을 읽어 정보를 정리하는 일 포함 |
| `experiment` | 실험·소재·판정. 핵심 도메인이다 |
| `learning` | 배운 것 기록, 다음 실험 제안 |
| `creative` | AI로 카피·이미지 만들기 |
| `meta` | Meta 계정 연결, 캠페인 게재, 성과 가져오기 |
| `job` | 작업 큐와 스케줄러 |
| `demo` | 데모 팀, 성과 시뮬레이터, 빨리 감기 |

### 모듈 사이 흐름의 예

1. `experiment`가 실험을 게재하면 `ExperimentLaunched` 이벤트를 낸다.
2. `job`이 정해진 주기마다 성과 수집 작업을 만든다.
3. 성과 수집은 `PerformanceSource` 인터페이스로 숫자를 가져온다.
   - 실제 광고 계정이면 Meta 성과 API를 쓴다.
   - 샌드박스 계정이나 데모 팀면 성과 시뮬레이터를 쓴다.
4. `experiment`가 판정을 계산하고, 판정이 나오면 `VerdictReached` 이벤트를 낸다.
5. 사용자가 판정을 확정하면 `learning`이 배운 것을 만든다.

Meta 샌드박스 계정은 광고를 만들 수는 있지만 성과 숫자를 주지 않는다([Meta 개발자 블로그, 2023](https://developers.secure.facebook.com/blog/post/2023/06/21/marketing-api-sandbox-capability-now-re-enabled)).
그래서 3번의 갈림길이 필요하다. 판정 이후 코드는 숫자가 어디서 왔는지 모른다.

## 4. 판정 방식

- 소재마다 「클릭 수 / 노출 수」(또는 「구매 수 / 클릭 수」)를 베타 분포로 놓는다.
- 무작위 표본을 1만 번 뽑아 소재마다 「가장 좋을 확률」을 계산한다.
- 판정 조건:
  - 한 소재의 확률이 95% 이상이고, 소재마다 노출이 최소 기준(예: 1,000회)을 넘으면 그 소재를 승자로 정한다.
  - 기간이 끝났는데 조건을 못 채우면 「결론 없음」으로 정한다.
- 「많이 알리기」 목표의 판정 지표인 CPM(노출 천 회당 비용)은 비율이 아니라서 이 방식을 쓸 수 없다. 이 목표는 1차에서 「노출 최소 기준을 넘긴 뒤 CPM이 10% 이상 낮은 쪽」으로 단순하게 판정한다.
- 판정 계산은 외부 의존 없는 순수 함수로 만든다. 단위 테스트를 가장 촘촘하게 붙이는 곳이다.

## 5. 데이터 모델 (첫 버전)

```
users             가입한 사람
teams             대행사 조직 하나. 데모 팀 여부 표시 (지금 코드는 workspaces, 백엔드 첫 티켓에서 바꾼다)
memberships       users ↔ teams, 역할(팀장·게재 담당·검토 담당)
clients           team_id, 고객사 이름, 영업 단계 (1차는 화면만. 표는 백엔드 범위가 정해지면 만든다)
meta_connections  브랜드의 Meta 토큰(암호화), 광고 계정 ID, 샌드박스 여부
brands            client_id, 이름, 톤, 타깃 설명, 한 달 예산 상한
products          brand_id, 이름, 가격, 특징, 원본 URL, 이미지
experiments       brand_id, 질문, 바꾸는 요소(lever), 목표, 예산, 기간, 상태, 기준 소재 ID
variants          experiment_id, 카피, 이미지, Meta 광고 ID
metric_snapshots  variant_id, 수집 시각, 노출·클릭·구매·지출 (누적값)
verdicts          experiment_id, 승자 variant_id 또는 결론 없음, 확률, 차이 크기
learnings         brand_id, verdict_id, 문장, 요소, 확신 정도
jobs              종류, 대상 ID, 상태, 시도 횟수, 다음 실행 시각, 오류 메시지
```

실험 상태는 다음 순서로 바뀐다. 상태값은 코드에서 enum으로 고정한다.

```
초안 → 게재 중 → 진행 중 → 판정 나옴 → 확정됨
                  └→ 문제 생김 (광고 거절·예산 소진)
```

## 6. 로그인과 데모

- 로그인은 Facebook 로그인 하나다. 같은 동의 화면에서 광고 권한(`ads_management`)도 함께 받는다.
- Spring Security가 OAuth 처리를 맡는다. 로그인 상태는 HttpOnly 세션 쿠키로 유지하고, 세션은 DB에 저장한다(Spring Session JDBC).
- 「데모로 둘러보기」 버튼을 누르면 손님 계정과 시드 데이터가 든 데모 팀가 만들어진다. 손님 데이터는 24시간 뒤 지운다.
- Meta 앱은 개발 모드로 둔다. 개발 모드에서는 앱에 테스터로 등록한 사람만 Facebook 로그인을 쓸 수 있다. 포트폴리오를 보는 사람은 데모로 둘러보면 되므로 앱 심사는 받지 않는다.

## 7. 배포

| 대상 | 서비스 | 비용 |
|---|---|---|
| 웹 | Cloudflare Pages (`adflow.pages.dev`) | 무료 |
| API + DB | Oracle Cloud(OCI) 서울 리전 Always Free 서버 1대에 Spring과 Postgres를 docker compose로 띄운다 | 무료 사용량 안에서 0원 |
| 이미지 | 1차는 목업. 실제 연동 때 Cloudflare R2 | 무료 범위 |

- Pages Function은 IP 주소로 직접 요청을 보낼 수 없다. 그래서 OCI 서버에 도메인 이름이 필요하다. 1차는 `<서버IP>.sslip.io`처럼 IP를 이름으로 바꿔 주는 무료 서비스와 Caddy(HTTPS 인증서 자동 발급)를 쓴다.
- OCI는 Pay As You Go로 전환해도 무료 사용량 안에서는 요금이 없다. 홈 리전은 가입 후 바꿀 수 없으니 서울(ap-seoul-1)로 고른다.
- 로컬은 `docker compose`로 Postgres만 띄운다. 외부 연동이 목업이라 MinIO는 아직 필요 없다.
- GitHub Actions에서 웹 타입 검사·테스트와 API 테스트(Testcontainers)를 돌린다.
- 계약 파일(`openapi.json`)이 현재 컨트롤러와 다르면 API 테스트가 실패한다. 기존 버전의 방식을 그대로 가져온다.

## 8. 테스트

테스트 층(어떤 테스트를 어느 도구로 어디에 두는지)과 검증 명령은 [AGENTS.md](../AGENTS.md)의 「테스트 규칙」·「검증」이 정한다. 아래는 1차에서 꼭 있어야 하는 테스트다.

| 대상 | 층 |
|---|---|
| 판정 계산. 경계값(노출 부족, 동률, 기간 종료)을 모두 넣는다 | API 단위 (JUnit) |
| 저장소·작업 큐 | API 통합 (JUnit + Testcontainers, `@Tag("docker")`) |
| 모듈 경계 | `ModularityTest` |
| 화면 안의 계산·표시 규칙 | 웹 단위 (Vitest) |
| 데모로 둘러보기 → 실험 상세 → 빨리 감기 → 판정 확정 → 배운 것 확인 | 웹 흐름 (Playwright) |

## 9. 폴더 구조

```
adflow-new/
  apps/
    web/                Next.js
      src/app/          화면 라우트. 공개 페이지는 루트, 로그인 뒤 화면은 /app 아래
      src/features/     기능별 컴포넌트·훅
      functions/        Cloudflare Pages Function (/api 프록시)
    api/                Spring Boot
      src/main/java/dev/adflow/
        workspace/ brand/ experiment/ learning/ creative/ meta/ job/ demo/
      src/main/resources/db/migration/   Flyway SQL
  packages/
    contracts/          openapi.json + 생성된 TS 타입
  docs/                 기획·설계 문서
  docker-compose.yml    Postgres (로컬 개발용)
  pnpm-workspace.yaml
```

## 10. 정한 것 (2026-11-11)

| 항목 | 결정 |
|---|---|
| 외부 연동 | Meta·Claude·Gemini·R2는 1차에 목업으로 만든다. 나중에 실제 구현으로 갈아 끼운다 |
| 백엔드 배포 | OCI 서울 리전 Always Free 서버 |
| 프론트 배포 | Cloudflare Pages(`*.pages.dev`), Next.js 정적 내보내기 |
| Java 패키지 | `dev.adflow` |
| 웹 폴더 구조 | `src/features/<기능>` 하나로 단순하게 간다. FSD 층 나누기는 하지 않는다 |
| 모니터링 | GA4와 Microsoft Clarity를 붙인다 (11장) |
| SEO | 공개 페이지만 검색에 노출하고, 로그인 뒤 화면은 `/app` 아래에 두고 막는다 (11장) |

## 11. 모니터링과 SEO

### 11-1. 주소를 두 영역으로 나눈다

| 영역 | 주소 | 검색 노출 | 예시 |
|---|---|---|---|
| 공개 페이지 | 루트 | 노출한다 | `/` 소개, `/privacy`, `/terms` |
| 앱 화면 | `/app/*` | 막는다 | `/app/home`, `/app/experiments`, `/app/experiments/detail?id=...` |

- 주소만 보고 영역이 갈리니까 `robots.txt` 한 줄(`Disallow: /app/`)로 앱 화면 전체를 막을 수 있다.
- 앱 화면 레이아웃에는 `noindex`도 함께 넣는다. 다른 사이트에 링크가 걸려도 검색 결과에 뜨지 않게 하기 위해서다.
- GA4에서도 주소 앞부분으로 「방문자가 본 소개 페이지」와 「사용자가 쓴 앱 화면」을 쉽게 나눠 볼 수 있다.

### 11-2. SEO 기본값

- 루트 레이아웃 메타데이터에 사이트 주소(`metadataBase`), 제목 틀(`%s | AdFlow`), 설명, Open Graph(공유 미리보기), 언어(`ko_KR`)를 넣는다.
- `robots.txt`와 `sitemap.xml`은 Next.js 파일 규칙(`robots.ts`·`sitemap.ts`)으로 만든다. 정적 내보내기에서도 빌드할 때 파일로 나온다.
- Google Search Console과 네이버 서치어드바이저 소유 확인 값은 환경변수로 받는다. 값이 없으면 태그를 넣지 않는다.
- 공유 미리보기 이미지(`opengraph-image`)와 소개 페이지 문구는 소개 페이지 디자인이 나오면 만든다.
- 정적 내보내기라서 공개 페이지는 처음부터 HTML로 나온다. 검색 로봇이 자바스크립트를 실행하지 않아도 내용을 읽을 수 있다.

### 11-3. GA4와 Clarity

| 도구 | 보는 것 |
|---|---|
| GA4 | 방문·유입 경로, 핵심 흐름 단계별 이탈 (아래 이벤트) |
| Clarity | 화면 녹화와 히트맵. 사용자가 어디서 헤매는지 본다 |

- 두 스크립트 모두 측정 ID 환경변수(`NEXT_PUBLIC_GA_ID`, `NEXT_PUBLIC_CLARITY_ID`)가 있을 때만 넣는다. 로컬 개발에서는 값을 비워 두니 기록이 섞이지 않는다.
- 정적 내보내기라서 이 값은 빌드할 때 화면 파일에 박힌다. Cloudflare Pages 빌드 환경변수에 넣는다.
- 화면 이동은 GA4의 기본 기능(브라우저 기록 변화 감지)이 페이지 조회로 잡는다. 따로 코드를 넣지 않는다.

**핵심 흐름 이벤트** (기능을 만들 때 함께 넣는다)

| 이벤트 | 언제 |
|---|---|
| `demo_start` | 「데모로 둘러보기」를 눌렀을 때 |
| `experiment_create` | 실험 초안을 저장했을 때 |
| `experiment_launch` | 게재하기를 눌렀을 때 |
| `verdict_confirm` | 판정을 확정했을 때 |
| `next_experiment_accept` | 제안된 다음 실험을 승인했을 때 |

`demo_start`부터 `experiment_launch`까지 걸린 시간이 02 문서의 「첫 게재까지 10분」 목표를 재는 기준이다.

**개인정보**

- 이벤트에 이메일·이름·광고 카피 같은 사용자 입력값을 넣지 않는다. ID는 내부 UUID만 쓴다.
- Clarity는 입력창을 기본으로 가린다. 브랜드 정보·카피처럼 사용자가 입력한 내용이 화면에 보이는 영역에는 `data-clarity-mask="true"`를 붙인다.
- 개인정보 처리방침(`/privacy`)에 GA4·Clarity 사용과 쿠키 수집을 적는다.
