# AI 에이전트 규칙

Claude Code·Codex 등 모든 에이전트가 따르는 규칙이에요. 작업 전에 `docs/`의 기획·설계 문서를 먼저 읽어요.

## 구조 규칙

- 도메인 로직·외부 API 호출·스케줄러는 전부 `apps/api`(Spring)에 둬요. `apps/web`은 화면만 맡아요.
- `apps/web`은 정적 내보내기(`output: 'export'`)로 배포해요. 서버 기능(API 라우트, 서버 액션, 동적 경로의 런타임 렌더링)을 쓰지 않아요. 상세 화면은 `/app/experiments/detail?id=...`처럼 쿼리로 ID를 받아요.
- 웹은 `src/lib/api.ts`의 `api` 클라이언트로만 Spring을 호출해요. 타입은 `@adflow/contracts`에서 가져와요.
- Spring 모듈(`dev.adflow.<모듈>`)은 다른 모듈의 하위 패키지를 참조하지 않아요. `ModularityTest`가 깨지면 경계를 넘은 거예요.
- 외부 연동은 인터페이스 뒤에 두고, `adflow.integrations.*` 설정으로 구현을 골라요.
- DB 스키마는 Flyway(`apps/api/src/main/resources/db/migration`)로만 바꿔요.

## SEO와 모니터링 규칙 (설계 문서 11장)

- 로그인 뒤 화면은 전부 `src/app/app/` 아래(`/app/*` 주소)에 만들어요. 이 영역은 검색에서 막혀 있어요.
- 공개 페이지를 추가하면 `src/lib/site.ts`의 `PUBLIC_PATHS`에 넣고, 페이지마다 `metadata`(제목·설명·`alternates.canonical`)를 정해요. 대표 주소(canonical)를 루트 레이아웃에 넣으면 모든 페이지가 첫 화면을 가리키게 되니 넣지 않아요.
- 핵심 흐름 이벤트(`demo_start` 등)를 넣을 때 이메일·이름·광고 카피 같은 사용자 입력값을 이벤트에 싣지 않아요.
- 사용자가 입력한 내용이 보이는 영역에는 `data-clarity-mask="true"`를 붙여요.

## 하지 말 것

- `.env*` 파일을 커밋하지 않아요.
- 사용자 동의 없이 destructive git 명령(`reset --hard`, `push --force`, `branch -D`)을 쓰지 않아요.
- 사용자 확인 없이 새 패키지를 설치하지 않아요.
- 코드가 스스로 설명하는 내용을 주석으로 반복하지 않아요. 주석은 「왜」가 비자명할 때만 써요.

## 커밋 메시지

`type(scope): 한국어 설명` 형식이에요. type은 `feat` · `fix` · `refactor` · `style` · `test` · `docs` · `chore`예요.

## 검증

작업을 끝냈다고 말하기 전에 바뀐 쪽의 명령을 실제로 돌려요.

- 웹: `pnpm --filter web typecheck` · `pnpm --filter web lint` · `pnpm build`
- API: `cd apps/api && ./gradlew test`
