# Implementation Log: 2026-11-28-skip-seed-when-data-exists

> Owner: `test-engineer` (red) + `implementer` (green/refactor/simplify) · Phase 4
> One block appended per phase per task. Newest at the bottom.

---

### T-001 — red
- when: 2026-11-28T10:00:38Z (red 실행 시 테스트 출력의 `createdDate` 시계 기준, KST 19:00:38)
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

### T-002 — red
- when: ~2026-11-28T10:02:00Z (근사값: T-001 커밋 10:01:49Z 이후, T-002 커밋 10:02:41Z 이전. 정확한 실행 시각은 기록하지 못함)
- tests (`com.keycloak.userstorage.DataInitializerTest`):
  - `initData_storeHasUsers_logsOneInfoLine` — `@Tag("AC-007")` — Logback `ListAppender`를 `DataInitializer` 로거에 붙여 INFO 1건을 단언
  - AC-006은 별도 테스트 없음: 이 태스크 완료 후 전체 스위트 결과로 확인 (03-design Test strategy)
- command: `./gradlew test --tests 'com.keycloak.userstorage.DataInitializerTest'`
- result: 6 tests, 1 FAIL (expected), 5 PASS (T-001 테스트 무영향)
- excerpt:
  ```
  AC-007 AssertionFailedError: expected: <1> but was: <0> — skip 경로에서 로그가 한 줄도 남지 않음
  ```

### T-002 — green
- files touched: `src/main/java/com/keycloak/userstorage/DataInitializer.java` (`@Slf4j` 추가, 가드 분기에 `log.info` 한 줄, 건수를 지역 변수 `existingUserCount`로 받음)
- commands: `./gradlew test --tests 'com.keycloak.userstorage.DataInitializerTest'`, `./gradlew test`
- result: PASS — class 6/6, full suite 77 tests, 0 failures, 0 errors, 0 skipped (AC-006: baseline 대비 회귀 없음)

### T-002 — refactor
- changes: 없음. 가드와 로그가 한 분기 안에 모여 있고 중복이 없다.
- result: PASS — suite green (코드 변경 없음)

### T-002 — simplify
- changes: 없음. 지역 변수는 조건과 로그가 같은 값을 쓰기 위해 필요하고, 로그 문구는 한 줄이다.
- result: PASS — suite green (코드 변경 없음)
- `.tdd-state.json`: T-002 phase = done
