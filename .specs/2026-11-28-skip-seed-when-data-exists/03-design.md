# Design: 2026-11-28-skip-seed-when-data-exists

> Owner: `architect` · Phase 3 · Template: `.claude/templates/design.template.md`
>
> No new behaviour or NFR beyond `01-spec.md`. A gap → `Q-NNN` here, bounce to `spec-author`.

## Architecture overview
- Component map: 기동 시 1회 실행되는 `DataInitializer`(`@Component`, 최상위 패키지) → `UserRepository` / `CredentialDataRepository`.
  Controller/Service 계층은 관여하지 않는다. 엔드포인트와 Service 시그니처는 변하지 않는다.
- 변경: `initData()` 맨 앞에 가드를 추가한다 — `userRepository.count() > 0`이면 정보 로그 한 줄(AC-007) 후 반환한다.
  가드 뒤의 사용자 · 자격 증명 적재 코드는 그대로다(AC-001, AC-006).
- `DataInitializer`에 Lombok `@Slf4j`를 추가한다 (`spring-logging`: 수동 로거 금지, `System.out` 금지).
- New/changed packages: 없음.
- ADRs: [ADR-001](adr/ADR-001-seed-guard-on-user-count.md) (파일 존재 여부 대신 사용자 수로 판단)

## Module boundaries (ArchUnit)
- 새 경계 없음. `DataInitializer`는 기존처럼 Repository만 호출한다.
- 이 repo의 `archunit` 레이어는 아직 `skipped`(`_onboarding.md`)라 규칙 추가는 불필요하다.

## API Contract (OpenAPI sketch)
- 신규/변경 엔드포인트 없음. 응답 형식과 상태코드는 그대로다.

## Data model
- Entities touched: 없음. `User` / `USER_ATTRIBUTES` / `CredentialData` 스키마 변경 없음.
- H2 `ddl-auto=update` — 마이그레이션 파일 없음. schema-affecting change: no.
- `User.attributes`는 계속 null이 아니다: 가드는 적재 경로를 건너뛸 뿐이고, 적재 경로의 null 처리(`new HashMap<>()`)는 그대로다.

## Error model
- 해당 없음 (엔드포인트 변경 없음). 가드는 예외를 던지지 않는다.

## Logging
- 신규 `log.info` 1곳: 가드가 시드 적재를 건너뛸 때. 기존 사용자 수를 인자로 넣어 한 줄로 남긴다.
  메시지 문구는 구현자가 정한다. 테스트는 레벨(INFO)과 건수(1건)만 단언하고 문구는 단언하지 않는다.
- 시드를 적재하는 경로에는 새 로그를 추가하지 않는다 (스펙에 없음).

## NFRs
> `01-spec.md`가 요구하는 것만.
- (none)

## Test strategy
`spring-unit-testing` 기본 정책에 따라 단위 테스트만 쓴다 (통합 테스트는 요청이 없어 쓰지 않는다).
- 대상 클래스: `DataInitializer` (최상위 패키지) → 테스트: `src/test/java/com/keycloak/userstorage/DataInitializerTest.java` (패키지 미러링 규칙).
- 평범한 Mockito: `@ExtendWith(MockitoExtension.class)` + 두 Repository `@Mock` + `@InjectMocks DataInitializer`
  (필드 `@Autowired` 주입은 `@InjectMocks`가 채운다). Spring 컨텍스트 없음, `initData()`를 직접 호출한다.
- AC → 단언:
  - AC-001: `count()` 미스텁(기본 0) → 두 Repository의 `save`가 `user-data.json` 항목 수만큼 호출된다.
  - AC-002: `count()` → 1 → `userRepository.save` 호출 0회.
  - AC-003: `count()` → 1 → `credentialDataRepository.save` 호출 0회.
  - AC-004: `count()` → 1 → `userRepository`에 `count()` 외 상호작용 없음 (`verifyNoMoreInteractions`) — 기존 사용자 행을 건드리지 않는다.
  - AC-005: `count()` → 시드 수보다 1 적은 값 → `userRepository.save` 호출 0회 (삭제된 시드 사용자 미복원).
  - AC-007: Logback `ListAppender`를 `DataInitializer` 로거에 붙여 `count()` → 1일 때 INFO 이벤트가 정확히 1건인지 확인한다.
  - AC-006: 코드가 아니라 `/validate`의 `unit` 게이트 결과(baseline 대비 회귀 0)로 확인한다.
- Strict stubs 주의: AC-001 테스트는 `count()`를 스텁하지 않는다. 현재 코드가 `count()`를 호출하지 않으므로, 스텁하면 red 단계에서 `UnnecessaryStubbingException`이 AC 이유가 아닌 실패로 섞인다.

## Risks & rollback
- Risk: 파일 DB에서 사용자는 있고 자격 증명만 없는 부분 상태는 복구되지 않는다 — Mitigation: Non-Goals에 명시, 이 변경 범위 밖.
- Risk: 메모리 모드 동작 변화 — Mitigation: 가드는 빈 저장소에서 통과하므로 불변. AC-001 단위 테스트와 기존 통합 테스트(AC-006)가 보호한다.
- Rollback: 커밋 revert. 스키마 영향 없음.

## Open Questions
- (없음)

## Resolved Questions
- (none yet)

## Design-review sign-off
- [x] `.claude/checklists/design-review.md` passes.
- [x] Every AC reachable from ≥1 task in `04-tasks.md`.
- [x] No unresolved `Q-NNN`.
