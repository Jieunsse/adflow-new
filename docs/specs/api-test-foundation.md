# API 테스트 기반

상태: 확정 (2026-11-30)
시작 커밋: 427235f

## 목표

백엔드 기능 티켓을 시작하기 전에, 구현하는 쪽이 매번 새로 정하지 않아도 되도록 테스트 쓰는 방식을 코드와 규칙으로 정해 둔다.
테스트끼리 데이터가 섞이지 않고, API는 실제 HTTP로 부르고, 시간은 테스트에서 바꿀 수 있고, API 계약이 어긋나면 테스트가 실패한다.

## 완료 조건

- 통합 테스트는 공통 기반 클래스 하나를 상속해서 쓴다. Postgres 컨테이너 설정은 한 곳에만 있고, `TestApiApplication`(E2E용 기동점)도 같은 설정을 쓴다.
- 각 통합 테스트는 모든 테이블이 빈 상태에서 시작한다.
- 통합 테스트는 실제 HTTP로 API를 부른다.
- 앱 코드는 현재 시각을 `Clock` 빈에서만 얻는다. 테스트는 그 시계를 고정하고 앞으로 돌릴 수 있다. 앱 코드가 `Clock` 없이 `now()`를 부르면 테스트가 실패한다.
- 실행 중인 앱의 OpenAPI 문서와 `packages/contracts/openapi.json`이 다르면 테스트가 실패하고, 실패 메시지가 고치는 방법을 알려 준다.
- AGENTS.md 테스트 규칙에 위 방식과 함께 「외부 연동 실패 테스트」, 「작업 큐 테스트」 규칙이 들어간다. (Claude가 직접 쓴다)

## 제외 범위

- 외부 연동 실패와 작업 큐의 실제 테스트. 지금은 이것을 쓰는 도메인 코드가 없어서 규칙만 정하고, 테스트는 해당 기능 티켓에서 쓴다.
- 테스트 실행 속도 최적화(컨테이너를 JVM 하나에 하나만 띄우기 등). 느려지면 그때 한다.
- 데모의 「빨리 감기」처럼 운영 중에 시간을 바꾸는 기능.
- `pnpm contracts:generate` 스크립트 변경.

## 경계 목록

| # | 경계 | 층 | 잡는 것 | 놓치는 것 |
|---|---|---|---|---|
| 1 | 앞 테스트가 `workspaces`에 행을 저장해도, 다음 테스트를 시작할 때 모든 테이블(Flyway 이력 제외)이 비어 있다 | API 통합 | 테스트 순서에 따라 결과가 달라지는 문제 | 테스트가 끝난 뒤에도 도는 비동기 작업이 남기는 데이터 |
| 2 | 기반 클래스로 `GET /api/actuator/health`를 실제 HTTP로 부르면 200과 `status: UP`을 받는다 | API 통합 | 실제 포트·필터·JSON 직렬화까지 거친 API 호출 방식이 동작하는지 | 인증(아직 없음) |
| 3 | 기반 클래스에서 받은 테스트 시계가 앱의 `Clock` 빈과 같은 객체이고, 1시간 앞으로 돌리면 앱의 `Clock` 빈이 돌려주는 시각도 1시간 뒤가 된다 | API 통합 | 테스트 시계가 앱 시계를 실제로 대신하는지 | 앱 코드가 시계를 안 쓰는 경우 (#4가 잡는다) |
| 4 | `dev.adflow` 앱 코드(테스트 제외)에 `Instant.now()`, `LocalDateTime.now()`, `LocalDate.now()`, `OffsetDateTime.now()`, `ZonedDateTime.now()`, `System.currentTimeMillis()`를 부르는 곳이 있으면 실패한다. `now(Clock)`은 허용한다 | API 단위 | 시계를 거치지 않는 시간 사용 | DB의 `default now()`처럼 SQL에서 정하는 시각 |
| 5 | 실행 중인 앱의 `/api/openapi` 응답과 `packages/contracts/openapi.json`이 `servers` 항목을 빼고 같다. 다르면 「`pnpm contracts:generate`로 다시 만드세요」가 실패 메시지에 들어간다 | API 통합 | 컨트롤러를 바꾸고 계약 파일을 다시 만들지 않은 경우 | 웹이 새 타입을 실제로 쓰는지 (웹 typecheck가 잡는다) |

## 티켓

### T1 통합 테스트 기반과 시계 (먼저 끝나야 하는 티켓: 없음)

- 완료 조건: 위 1~4번째
- 경계: #1, #2, #3, #4
- 바뀔 곳:
  - `apps/api/src/test/java/dev/adflow/`: 공통 컨테이너 설정, 통합 테스트 기반 클래스, 테스트 시계, 경계 테스트
  - `ApiApplicationTests`, `TestApiApplication`: 공통 설정을 쓰도록 바꾼다
  - `apps/api/src/main/java/dev/adflow/`: 시스템 시계를 돌려주는 `Clock` 빈
- 정한 방식:
  - 기반 클래스: `@SpringBootTest(webEnvironment = RANDOM_PORT)`, `@AutoConfigureRestTestClient`, 공통 컨테이너 설정 `@Import`, `@Tag("docker")`. API는 `RestTestClient`로 부른다.
  - 데이터 정리: 각 테스트 전에 `flyway_schema_history`를 뺀 public 스키마의 모든 테이블을 한 번에 `TRUNCATE ... CASCADE`한다. HTTP 요청은 다른 스레드에서 돌아서 테스트 트랜잭션 롤백으로는 지워지지 않기 때문이다.
  - 테스트 시계: 앞으로 돌릴 수 있는 `Clock` 구현을 테스트 설정에서 앱의 `Clock` 빈 대신 넣는다. 각 테스트 전에 정해진 시각으로 되돌린다.
  - #4는 ArchUnit으로 쓴다. ArchUnit은 Spring Modulith를 통해 이미 들어와 있다. 컴파일에 필요하면 `build.gradle.kts`에 버전 없이 `testImplementation("com.tngtech.archunit:archunit")`만 더할 수 있다. 다른 패키지는 더하지 않는다.

### T2 API 계약 테스트 (먼저 끝나야 하는 티켓: T1)

- 완료 조건: 위 5번째
- 경계: #5
- 바뀔 곳: `apps/api/src/test/java/dev/adflow/` 계약 테스트 하나
- 정한 방식: T1의 기반 클래스를 상속한다. 두 JSON을 트리로 읽어 `servers`를 지우고 비교한다. 계약 파일 경로는 Gradle 프로젝트 폴더(`apps/api`) 기준 `../../packages/contracts/openapi.json`이다.

## 미결정

- 없음
