# AI 에이전트 규칙

Claude Code·Codex 등 모든 에이전트가 따르는 규칙이에요. 작업 전에 `docs/`의 기획·설계 문서를 먼저 읽어요.

## 구조 규칙

- 도메인 로직·외부 API 호출·스케줄러는 전부 `apps/api`(Spring)에 둬요. `apps/web`은 화면만 맡아요.
- `apps/web`은 정적 내보내기(`output: 'export'`)로 배포해요. 서버 기능(API 라우트, 서버 액션, 동적 경로의 런타임 렌더링)을 쓰지 않아요. 상세 화면은 `/experiments/detail?id=...`처럼 쿼리로 ID를 받아요.
- 웹은 `src/lib/api.ts`의 `api` 클라이언트로만 Spring을 호출해요. 타입은 `@adflow/contracts`에서 가져와요.
- Spring 모듈(`dev.adflow.<모듈>`)은 다른 모듈의 하위 패키지를 참조하지 않아요. `ModularityTest`가 깨지면 경계를 넘은 거예요.
- 외부 연동은 인터페이스 뒤에 두고, `adflow.integrations.*` 설정으로 구현을 골라요.
- DB 스키마는 Flyway(`apps/api/src/main/resources/db/migration`)로만 바꿔요.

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
