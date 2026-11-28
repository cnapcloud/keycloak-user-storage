# Code Review: 2026-11-28-skip-seed-when-data-exists

> Owner: `validator` (review hat) · Phase 6 · Template: `.claude/templates/code-review.template.md`
> Diff: `git diff main...HEAD` (`main` == `origin/main` == `acac63c`, 따라서 feature 범위와 일치) · Validation verdict: WARN

## Final verdict
**Approve with waivers** — `must-fix` 0건. waiver 1건(AC-006 전용 테스트 없음)은 ADR-002가 근거.

## Findings
| ID | Severity | File:line | Finding | Suggested change |
|----|----------|-----------|---------|------------------|
| F-001 | should-fix | `.specs/2026-11-28-skip-seed-when-data-exists/` (working tree, uncommitted) | 커밋된 `05-implementation-log.md`와 `.tdd-state.json`에는 실측이 아닌 추정 `red_at` 시각(10:05Z, 10:40Z — 미래 시각)이 들어 있다. 정정본, 그리고 `07-validation-report.md` · `07a-traceability.md` · `adr/ADR-002-*.md` · 이 리뷰는 아직 커밋되지 않았다. | 위 파일들을 마지막 커밋에 포함해 정정이 이력에 남게 한다. |
| F-002 | nit | `src/main/java/com/keycloak/userstorage/DataInitializer.java:25-29` | 필드 `@Autowired` 주입. 기존 코드 그대로이고 이번 diff가 만든 것이 아니다. | 이 클래스를 다시 건드릴 때 생성자 주입으로 바꾼다. 이번 범위 아님. |
| F-003 | nit | `src/test/java/com/keycloak/userstorage/DataInitializerTest.java` (전체) | 단위 테스트는 Mockito로 가드 로직만 검증한다. 목적이었던 "H2 파일 모드에서 재시작 후 데이터 유지"를 실제 파일 DB + Hibernate `update` + 재기동으로 확인한 테스트나 수동 검증은 없다 (`spring-unit-testing` 기본 정책상 통합 테스트는 요청이 없어 쓰지 않았다). 리뷰 중 수동 검증을 시도했으나 실행 권한이 거부되어 하지 못했다. | 한 번 수동 확인을 권한다 (아래 Manual check). 필요하면 통합 테스트는 사용자가 요청할 때 별도 태스크로 추가한다. |
| F-004 | praise | `src/main/java/com/keycloak/userstorage/DataInitializer.java:34-38` | 변경이 가드 한 분기와 로그 한 줄로 최소다. 지역 변수 하나로 조건과 로그가 같은 값을 쓴다. 적재 코드는 건드리지 않았다. | — |
| F-005 | praise | `.specs/2026-11-28-skip-seed-when-data-exists/adr/` | "파일 존재 여부 대신 사용자 수" 결정과 AC-006 waiver가 각각 ADR로 남았다. 파일 존재 검사가 항상 참이 되는 이유가 근거와 함께 기록됐다. | — |

## Manual check (F-003)
```bash
export SPRING_DATASOURCE_URL='jdbc:h2:file:./data/usp;AUTO_SERVER=TRUE' SERVER_PORT=18081
java -jar build/libs/keycloak-user-storage-0.0.1-SNAPSHOT.jar   # 1회차: 시드 적재
curl -X DELETE http://localhost:18081/user/<john 의 id>         # 시드 사용자 삭제 후 종료
java -jar build/libs/keycloak-user-storage-0.0.1-SNAPSHOT.jar   # 2회차: 로그에 "Seed data load skipped", GET /user/count 가 1회차보다 1 적음
```
`./data`는 `.gitignore`에 없으므로 확인 후 삭제한다.

## Rubric section results
> From `.claude/skills/code-review-rubric/SKILL.md`.

| Section | Result | Notes |
|---------|--------|-------|
| 1 Traceability | ok (waiver) | 변경된 코드(가드 + 로그)는 AC-002~005, 007이 각각 실행하고 AC-001이 빈 저장소 경로를 보호한다. AC-006은 전용 테스트가 없고 ADR-002 waiver. 고아 코드 없음 |
| 2 Layer boundaries | ok | `DataInitializer`는 Repository만 호출한다. 새 의존 없음 |
| 3 Spring idioms | ok (nit) | Lombok `@Slf4j` 사용, 수동 로거 없음. 필드 주입은 기존 코드 (F-002) |
| 4 Error handling | n/a | 엔드포인트 변경 없음. 가드는 예외를 던지지 않는다 |
| 5 Data access | ok | `count()` 읽기만 추가. `User.attributes` 경로와 적재 코드 불변. 적재 경로의 `new HashMap<>()` null 처리 유지 |
| 6 Dates & serialisation | n/a | 날짜/직렬화 코드 변경 없음 |
| 7 Test quality | ok | 6개 `@Test` 전부 `@Tag("AC-NNN")` + `@DisplayName("T-NNN: given …, when …, then …")`. 반복 리터럴은 상수로 추출. Logback `ListAppender`는 `finally`에서 detach/stop. `@Disabled` 없음, 기존 단언 약화 없음. 로그 문구는 단언하지 않음 (설계대로) |
| 8 Clarity | ok | 가드는 early return 한 덩어리. 영리한 구문 없음 (F-004) |
| 9 Migration / contract | ok | 스키마, 엔티티, OpenAPI 변경 없음. 메모리 모드는 빈 저장소라 동작 불변 (전체 스위트 77건 통과) |

## Summary
- must-fix: 0 · should-fix: 1 · nit: 2 · praise: 2
- Waivers: AC-006 traceability → ADR-002
- 검증하지 못한 것: H2 파일 모드의 실제 재시작 동작 (F-003), 변경 라인 커버리지 실측 (jacoco XML 미활성)

## Next action
- Approve with waivers. F-001 반영(미커밋 산출물 포함) 후 커밋. 제안 커밋 메시지:
  ```
  docs(review): skip-seed-when-data-exists validate WARN / review Approve with waivers
  ```
  agent는 커밋 규칙을 따른다. 이 세션에서는 사용자가 커밋과 push를 명시적으로 요청했다.
