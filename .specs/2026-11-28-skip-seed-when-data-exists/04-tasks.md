# Tasks: 2026-11-28-skip-seed-when-data-exists

> Owner: `architect` · Phase 3 · Template: `.claude/templates/tasks.template.md`
>
> One task ≈ 1–4 h. Each task has `acs_covered`, `files_in_scope` (incl. a `src/test/**` file when it touches `src/main/**`), and gates. Executed by `/build <task-id>`.

## Inputs
- `03-design.md` revision: 2026-11-28 (git `acac63c` 기준)

## Task index
| ID | Title | acs_covered | depends_on | gates |
|----|-------|-------------|------------|-------|
| T-001 | 사용자가 있으면 시드 적재를 건너뛰는 가드 | AC-001, AC-002, AC-003, AC-004, AC-005 | — | unit, coverage |
| T-002 | 건너뛸 때 정보 로그 한 줄 + 전체 무회귀 확인 | AC-006, AC-007 | T-001 | unit, coverage |

## Tasks

### T-001: 사용자가 있으면 시드 적재를 건너뛰는 가드
- **acs_covered:** AC-001, AC-002, AC-003, AC-004, AC-005
- **files_in_scope:**
  - `src/main/java/com/keycloak/userstorage/DataInitializer.java`
  - `src/test/java/com/keycloak/userstorage/DataInitializerTest.java`
- **depends_on:** none
- **gates:** unit, coverage
- **estimated_phases:** [red, green, refactor, simplify]
  - red: AC-002~005 테스트가 현재 코드(가드 없음)에서 실패한다 — `save`가 `never()`가 아님. 한 번에 모두 작성해 `red_failure_excerpt` 기록.
    AC-001은 현재 동작의 characterization이라 바로 green이다 (강제로 red로 만들지 않는다).
  - green: `initData()` 맨 앞에 `if (userRepository.count() > 0) { return; }`.
- **estimated:** ~1.5 h
- **notes:** 평범한 Mockito, Spring 컨텍스트 없음. AC-001은 `count()`를 스텁하지 않는다 (strict stubs, 03-design 참조).
  AC-001의 기대 건수는 같은 `JacksonConfig.getMapper()`로 `user-data.json` 항목 수를 읽어 구한다. 하드코딩 금지.
  빈 저장소에서 자격 증명 `save`도 같은 건수로 호출되는지 함께 확인한다 (spec-review non-blocking 관찰).
  AC-005는 `count()`를 시드 수 - 1로 스텁한다. 이 태스크에서는 로그를 추가하지 않는다.

### T-002: 건너뛸 때 정보 로그 한 줄 + 전체 무회귀 확인
- **acs_covered:** AC-006, AC-007
- **files_in_scope:**
  - `src/main/java/com/keycloak/userstorage/DataInitializer.java`
  - `src/test/java/com/keycloak/userstorage/DataInitializerTest.java`
- **depends_on:** T-001
- **gates:** unit, coverage
- **estimated_phases:** [red, green, refactor, simplify]
  - red: AC-007 테스트 — `count()` → 1일 때 `DataInitializer` 로거에 INFO 이벤트가 정확히 1건 (현재는 0건).
  - green: `@Slf4j` 추가 + 가드 분기에 `log.info(...)` 한 줄. 기존 사용자 수를 인자로 넣는다.
- **estimated:** ~1 h
- **notes:** Logback `ListAppender`는 테스트 끝에서 반드시 detach/stop 한다 (다른 테스트로 누수 금지). 문구는 단언하지 않는다.
  AC-006은 코드 변경이 아니라 이 태스크 완료 후 `./gradlew test` 전체 실행으로 확인한다. 최종 판정은 `/validate`의 `unit` 게이트.

## Cross-cutting tasks (near the end)
- ArchUnit 규칙 추가: 해당 없음 (새 경계 없음, `archunit` 레이어 `skipped`).
- OpenAPI contract check: 해당 없음 (엔드포인트 변경 없음).

## Open Questions
- (없음)

## Sign-off
- [x] Every AC from `01-spec.md` is covered by ≥1 task. (AC-001~005 → T-001, AC-006~007 → T-002)
- [x] Every task touching `src/main/**` lists a `src/test/**` file.
- [x] Task index is in dependency order.
- [x] All `Q-NNN` resolved or deferred-with-rationale.
- [x] Reviewed by user on 2026-11-28 — "끝까지 진행해" 지시로 진행 승인 (개별 검토는 아님).
