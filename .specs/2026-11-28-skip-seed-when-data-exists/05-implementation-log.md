# Implementation Log: 2026-11-28-skip-seed-when-data-exists

> Owner: `test-engineer` (red) + `implementer` (green/refactor/simplify) · Phase 4
> One block appended per phase per task. Newest at the bottom.

---

### T-001 — red
- when: 2026-11-28T10:05:00Z
- tests (`com.keycloak.userstorage.DataInitializerTest`):
  - `initData_emptyStore_savesEverySeedUserAndCredential` — `@Tag("AC-001")` — characterization, 현재 동작이라 바로 PASS (강제로 red로 만들지 않음)
  - `initData_storeHasUsers_savesNoSeedUser` — `@Tag("AC-002")`
  - `initData_storeHasUsers_savesNoSeedCredential` — `@Tag("AC-003")`
  - `initData_storeHasUsers_leavesExistingUsersUntouched` — `@Tag("AC-004")`
  - `initData_oneSeedUserDeleted_doesNotRecreateIt` — `@Tag("AC-005")`
- command: `./gradlew test --tests 'com.keycloak.userstorage.DataInitializerTest'`
- result: 5 tests, 4 FAIL (expected), 1 PASS (AC-001 characterization)
- excerpt:
  ```
  AC-002 NeverWantedButInvoked: userRepository.save(any User) — invoked 16x by DataInitializer.initData (seed users saved despite existing users)
  AC-003 NoInteractionsWanted: credentialDataRepository — 16 save interactions at DataInitializer.initData
  AC-004 WantedButNotInvoked: userRepository.count() never called — no existence check, and saves happened
  AC-005 NeverWantedButInvoked: userRepository.save(any User) — deleted seed user would be recreated
  ```

### T-001 — green
- files touched: `src/main/java/com/keycloak/userstorage/DataInitializer.java` (`initData()` 맨 앞에 `if (userRepository.count() > 0) { return; }`)
- commands: `./gradlew test --tests 'com.keycloak.userstorage.DataInitializerTest'`, `./gradlew test`
- result: PASS — class 5/5, full suite 76 tests, 0 failures, 0 errors, 0 skipped (기존 71 + 신규 5)

### T-001 — refactor
- changes: 없음. 가드는 이미 early return 한 덩어리이고, 가드 뒤 적재 코드는 이 태스크 범위 밖이라 건드리지 않는다.
- result: PASS — suite green (코드 변경 없음)

### T-001 — simplify
- changes: 없음. 변경이 3줄(조건 + return)이라 줄일 것이 없다. 신규 로그는 T-002 범위.
- result: PASS — suite green (코드 변경 없음)
- `.tdd-state.json`: T-001 phase = done
