# Claude Code 가이드

공통 규칙(구조·테스트 층·검증·보고 형식)은 [AGENTS.md](./AGENTS.md)에 있어요. 먼저 읽고 따라요.
이 파일은 Claude만 쓰는 작업 순서예요. Codex는 이 파일을 읽지 않으니, Codex가 알아야 할 규칙은 AGENTS.md나 지시서에 넣어요.

## 문서 역할

| 문서 | 읽는 쪽 | 담는 것 |
|---|---|---|
| `AGENTS.md` | 모든 에이전트 | 구조 규칙, 테스트 층, 검증 명령, 보고 형식, 금지 사항 |
| `CLAUDE.md` (이 파일) | Claude | 작업 순서, 역할 분담, Codex 실행 방법, 이 레포에서 확인한 지뢰 |
| `docs/02-core-flow.md` · `docs/03-architecture.md` | 모두 | 확정된 흐름·구조. 기능이 바뀌면 여기를 먼저 고쳐요 |
| `docs/01-planning.md` | 모두 | 배경 참고. 02·03과 다르면 02·03을 따라요 |
| `docs/specs/<기능>.md` | 모두 | 기능 하나의 스펙·경계 목록·티켓. 구현의 근거예요 |
| `tmp/briefs/<기능>-T<n>.md` | Luna·Terra | 티켓 하나의 지시서. git에 올리지 않아요 |
| `tmp/reviews/<기능>-T<n>.md` | Luna·Claude | Terra의 티켓 리뷰 결과. git에 올리지 않아요 |

## 작업 순서

역할: **설계·지시서·기능 단위 최종 확인은 Claude, 티켓 구현과 수정은 Luna(Codex gpt-6-luna), 티켓 리뷰는 Terra(Codex gpt-6.1-terra)**. 전역 스킬 `/matt-codex-flow`의 순서를 이 레포에 맞춘 것이에요. 둘이 다르면 이 파일을 따라요.

기능 하나(티켓 T1~T3)는 이렇게 흘러가요.

```
Claude(Opus)    스펙 확정 → 시작 커밋 기록
Claude(Sonnet)  티켓마다 지시서
Luna            T1 구현 + 기본 검증
Terra           T1 리뷰 → 지적이 있으면 Luna가 고치고 Terra가 다시 리뷰 → T1 통과
Claude(Sonnet)  화면을 바꾼 티켓이면 pnpm build만 돌림
                (T2, T3도 같은 순서. 앞 티켓이 통과하기 전에는 다음 티켓을 시작하지 않아요)
Claude(Sonnet)  T1~T3를 한 번에 최종 확인 → 「완료」 또는 「미검증」 보고
```

### 1. 설계 (Opus)

1. 사용자와 질문·답을 주고받아 요구를 확정해요.
2. 아래 「스펙 형식」으로 `docs/specs/<기능>.md`를 써요.
3. 사용자에게 스펙·경계 목록·티켓을 보여 주고 확인을 받아요. 확인 전에는 지시서를 쓰지 않아요.
4. 확인을 받으면 상태를 「확정」으로 바꾸고, `git rev-parse HEAD` 값을 「시작 커밋」에 적어요. 최종 확인에서 E2E 실패를 확인할 때 이 커밋을 써요.

### 2. 지시서 (Sonnet)

티켓 하나당 지시서 하나예요. `~/.claude/codex-instruction-template.md`를 `tmp/briefs/<기능>-T<n>.md`로 채워요.

- 스펙 경로와 이 티켓의 경계 행을 그대로 옮겨요.
- 참조하는 파일·심볼은 실제로 Read한 것만 적어요.
- 검증 커맨드는 AGENTS.md 「기본」 단계 중 바뀌는 쪽 것을 그대로 넣어요.
- 「알려진 지뢰」에는 아래 「이 레포에서 확인한 지뢰」 중 해당하는 것만 넣어요.
- 화면 티켓은 Figma를 먼저 읽고 색·간격·글자 값을 읽은 그대로 적어요.
- 전역 스킬의 「Codex가 따를 사이클」 문구는 붙이지 않아요. AGENTS.md의 테스트 규칙과 보고 형식이 대신해요.

### 3. 티켓 구현 (Luna)

```bash
codex exec -m gpt-6-luna -s workspace-write \
  -c 'sandbox_workspace_write.writable_roots=["/Users/jieunsse/.gradle"]' \
  -c 'sandbox_workspace_write.network_access=true' \
  -C /Users/jieunsse/jieunsse/dev/adflow-new \
  "먼저 AGENTS.md를 읽어라. tmp/briefs/<기능>-T<n>.md대로만 구현하고, 기본 검증이 통과할 때까지 반복하고, AGENTS.md 「끝낼 때 보고」 형식으로 보고해라. 스코프 밖 리팩터와 읽기 외의 git 명령은 금지."
```

- Terra 리뷰에 지적이 있으면 같은 명령의 마지막 문장을 「tmp/reviews/<기능>-T<n>.md의 지적만 고쳐라」로 바꿔 다시 맡겨요.
- `--full-auto`는 Codex 0.172에서 없어진 옵션이라 쓰면 바로 실패해요. `--dangerously-bypass-approvals-and-sandbox`는 쓰지 않아요.
- Gradle이 `~/.gradle`에 잠금 파일을 쓰고 데몬과 소켓으로 통신하고, Testcontainers가 Docker 소켓을 써요. 위 두 설정이 없으면 API 테스트가 돌지 않아요. 네트워크를 연 만큼 지시서에서 패키지 설치 금지를 다시 적어요.

### 4. 티켓 리뷰 (Terra, 구현 맥락이 없는 새 세션)

```bash
codex exec -m gpt-6.1-terra -s workspace-write \
  -c 'sandbox_workspace_write.writable_roots=["/Users/jieunsse/.gradle"]' \
  -c 'sandbox_workspace_write.network_access=true' \
  -C /Users/jieunsse/jieunsse/dev/adflow-new \
  "먼저 AGENTS.md를 읽어라. docs/specs/<기능>.md와 tmp/briefs/<기능>-T<n>.md를 기준으로 이 티켓의 변경(스테이징되지 않은 변경: git diff, git status의 새 파일)을 AGENTS.md 「리뷰할 때」대로 리뷰하고, 결과를 tmp/reviews/<기능>-T<n>.md에만 써라. 다른 파일은 고치지 마라."
```

- Terra는 리뷰만 해요. 고치는 일은 3단계의 Luna가 해요. 리뷰한 쪽이 고치면 그 수정을 아무도 리뷰하지 않게 되기 때문이에요.
- Claude는 리뷰 파일 맨 위의 판정만 읽어요. 「통과」면 다음으로, 「수정 필요」면 Luna에게 돌려보내요. 같은 지적이 두 번 반복되면 Claude가 지시서나 스펙이 애매한지 확인해요.
- 티켓이 통과하면 Claude가 `git add -A`로 그 티켓의 변경을 스테이징해요. 커밋은 하지 않아요. 그래야 다음 티켓 리뷰에서 앞 티켓 변경이 섞이지 않아요. 티켓을 시작할 때 스테이징되지 않은 변경이 남아 있으면 먼저 정리해요.
- 화면(`apps/web`)을 바꾼 티켓은 통과 뒤에 Claude가 `pnpm build`만 돌려요. Codex 샌드박스에서는 build가 돌지 않아서, 빌드 문제를 기능 끝까지 미루지 않으려는 거예요.

### 5. 기능 단위 최종 확인 (Sonnet)

티켓이 모두 Terra를 통과하면 한 번에 확인해요. 아래를 전부 해야 「완료」예요.

1. 스펙의 완료 조건을 하나씩 대조하고, 티켓 사이의 연결(앞 티켓이 만든 API를 뒤 티켓 화면이 쓰는지 등)을 확인해요.
2. AGENTS.md 「전체」 검증을 직접 돌려요. Docker·포트가 필요해서 Bash 샌드박스를 끄고 돌려요.
3. 이번 기능에서 새로 쓴 E2E는 실패를 확인해요. 작업 중인 파일을 건드리지 않도록 별도 폴더를 써요.
   ```bash
   git worktree add /tmp/adflow-red <시작 커밋>
   cp apps/web/e2e/<새 spec 파일> /tmp/adflow-red/apps/web/e2e/
   (cd /tmp/adflow-red && pnpm install --frozen-lockfile && pnpm --filter web e2e)   # 실패해야 맞아요
   git worktree remove --force /tmp/adflow-red
   ```
   시작 커밋이 없거나 이 방법이 안 되면 그 E2E는 「실패 미확인」으로 보고해요. git stash는 작업 중인 파일을 건드릴 수 있어서 쓰지 않아요.
4. 스펙에서 「눈으로 확인」인 경계를 확인해요.
5. 보안·인증, 돈, 데이터 변경, API 계약이 걸린 변경은 Opus 리뷰로 넘겨요.
6. 보고해요. 전부 통과하면 「완료」, 하나라도 못 돌렸거나 확인하지 못했으면 「미검증: <항목과 이유>」예요. 리뷰에서 문제를 못 찾은 것은 통과가 아니에요.

### 6. 마무리

- 커밋·푸시는 사용자 확인 뒤에 해요.
- 어긋난 점은 이 파일의 「이 레포에서 확인한 지뢰」나 AGENTS.md에 한 줄씩 더해요. 기계로 잡을 수 있으면 lint·테스트로 옮겨요.

### 예외

한두 줄 수정, 문서·설정 수정, 사용자가 「Claude가 직접」이라고 한 일은 Claude가 구현해요. 테스트 규칙과 검증 기준은 같아요.

## 스펙 형식

```markdown
# <기능 이름>

상태: 초안 | 확정 (YYYY-MM-DD)
시작 커밋: <확정할 때 git rev-parse HEAD>

## 목표
<누가 무엇을 할 수 있게 되나. 한 문단.>

## 완료 조건
- <화면이나 API에서 관찰할 수 있는 문장>

## 제외 범위
- <이번에 하지 않는 것>

## 경계 목록
| # | 경계 | 층 | 잡는 것 | 놓치는 것 |
|---|---|---|---|---|
| 1 | <입력·상황 → 기대 결과> | 웹 단위 / 웹 흐름 / API 단위 / API 통합 / 눈으로 확인 | | |

## 티켓
### T1 <이름> (먼저 끝나야 하는 티켓: 없음)
- 완료 조건: <위 완료 조건 중 어느 것>
- 경계: #1, #2
- 바뀔 곳: <파일·폴더>

## 미결정
- <정하지 못한 것. 비어 있어야 확정할 수 있어요>
```

경계를 정하는 기준이에요.

- 완료 조건마다 경계가 하나 이상 있어야 해요. 테스트로 확인할 수 없는 것(Figma와 똑같은지 등)은 「눈으로 확인」이라고 적고 5단계에서 Claude가 확인해요.
- 경계는 가장 바깥(사용자 동작, API 호출)에서 잡는 것이 기본이에요. 계산 규칙만 안쪽(웹 단위·API 단위)으로 내려요.
- 웹 흐름(Playwright)은 느리니 사용자가 실제로 거치는 핵심 흐름에만 써요. 기능 하나에 한두 개예요.
- 실패 경우를 빠뜨리지 않게 확인해요: 권한·악용, 동시에 두 번 요청, 트랜잭션이 중간에 끊김, 외부 연동 실패, 받는 쪽 이름·형식(API 계약), 판정 경계값(노출 부족·동률·기간 종료).

## 이 레포에서 확인한 지뢰 (2026-11-30 실측)

- Codex 샌드박스는 네트워크를 열어야 Docker에 접근해요(닫으면 `docker.sock` 권한 오류). 위 실행 명령으로는 Testcontainers 통합 테스트가 돌아요.
- Codex 샌드박스에서 `pnpm build`와 E2E는 Turbopack 때문에 실패해요. 같은 샌드박스에서 node로 포트 열기, 파일 감시, `next build --webpack`은 돼요. Turbopack만 막혀요. 그래서 둘은 Claude가 돌려요.
- Claude Bash 샌드박스에서 Testcontainers는 Ryuk(정리용 컨테이너)에 연결하지 못해 실패해요. 전체 검증은 샌드박스를 끄고 돌려요.
- 3000·8080 포트에는 다른 작업 폴더(`orca/workspaces/...`, `.claude/worktrees/...`)의 서버가 떠 있을 수 있어요. E2E는 그래서 3100·18080 전용 포트로 이 체크아웃을 직접 띄워요.
- 로컬 Postgres(5432)는 작업 폴더끼리 같이 써요. 브랜치마다 Flyway 파일이 다르면 기동이 실패할 수 있어서, E2E는 `bootTestRun`으로 매번 새 컨테이너를 써요.
- 다른 곳에서 `bootRun`이 같은 `apps/api/build/`를 쓰는 동안 `./gradlew test --rerun-tasks`를 돌리면 `ClassNotFoundException`이 나요. `--rerun-tasks` 없이 돌려요.

## Claude 모델 기준

Opus 5.5 medium은 사용 한도가 있어서, 틀리면 되돌리는 비용이 큰 일에만 써요. 기준은 「이걸 틀리면 하루가 날아가는가?」예요.

- Opus: 설계 세션(요구 확정·스펙·경계 목록), 최종 확인에서 넘어온 보안·인증·돈·데이터 변경·API 계약 리뷰, 두세 번 고쳐도 안 잡히는 원인 불명 버그.
- Sonnet 5.5 이하: 지시서 작성, 티켓 뒤 `pnpm build`, 기능 단위 최종 확인, Figma 읽기, 한두 줄 수정, 문서·설정, 서버 켜기.
- 코드 구현(Luna)과 티켓 리뷰(Terra)는 Codex가 맡아서 Claude 한도를 쓰지 않아요.
- 설계가 끝나면 세션을 닫아요.
