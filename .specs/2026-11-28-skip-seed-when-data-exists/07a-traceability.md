# Traceability: 2026-11-28-skip-seed-when-data-exists

> Owner: `validator` · Phase 5
>
> `.claude/scripts/traceability.sh`의 출력은 사용하지 않았다. 이 스크립트는 `src/test/**` 전체의 `@Tag("AC-NNN")`을 feature 구분 없이 집계해서
> 다른 feature(`address-management` 등)의 태그를 이번 AC의 커버리지로 잘못 센다 (예: AC-006 `covered`는 거짓).
> 아래 표는 이 feature의 테스트 클래스 `DataInitializerTest`를 직접 읽어 만들었다.

| AC | Tasks | Tests | Status |
|----|-------|-------|--------|
| AC-001 | T-001 | `com.keycloak.userstorage.DataInitializerTest.initData_emptyStore_savesEverySeedUserAndCredential` | covered |
| AC-002 | T-001 | `com.keycloak.userstorage.DataInitializerTest.initData_storeHasUsers_savesNoSeedUser` | covered |
| AC-003 | T-001 | `com.keycloak.userstorage.DataInitializerTest.initData_storeHasUsers_savesNoSeedCredential` | covered |
| AC-004 | T-001 | `com.keycloak.userstorage.DataInitializerTest.initData_storeHasUsers_leavesExistingUsersUntouched` | covered |
| AC-005 | T-001 | `com.keycloak.userstorage.DataInitializerTest.initData_oneSeedUserDeleted_doesNotRecreateIt` | covered |
| AC-006 | T-002 | — (전용 테스트 없음) | gate-verified (waiver, `adr/ADR-002-ac006-verified-by-unit-gate.md`) |
| AC-007 | T-002 | `com.keycloak.userstorage.DataInitializerTest.initData_storeHasUsers_logsOneInfoLine` | covered |

_7 ACs, 6 with a dedicated tagged test, 1 gate-verified by waiver (AC-006), 0 MISSING without waiver._

## Orphans
- Orphan tests (no `@Tag`, not regression/utility): none. `DataInitializerTest`의 6개 `@Test` 전부 `@Tag("AC-NNN")`이 있다.
- Orphan code (new public method, no test, no AC): none. 변경된 코드는 `initData()`의 가드와 로그뿐이고 AC-002~005, 007이 각각 실행한다.
