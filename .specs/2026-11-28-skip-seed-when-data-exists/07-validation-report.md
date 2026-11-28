# Validation Report: 2026-11-28-skip-seed-when-data-exists

> Owner: `validator` · Phase 5 · Template: `.claude/templates/validation-report.template.md`
> Source: `build/harness-summary.json` (git ffbbda6, run 2026-11-28T10:02:49Z)

## Verdict
**WARN** — `unit` 게이트 77건 통과·실패 0건으로 baseline 대비 회귀 없음, AC 7건 중 6건은 전용 테스트가 있고 AC-006은 waiver(ADR-002)로 게이트 검증. 변경 라인 커버리지는 측정 도구가 꺼져 있어 `skipped`.

## Gate table
| Gate | Status | Value | Baseline | Note |
|------|--------|-------|----------|------|
| unit | pass | 77 tests, 0 failures, 0 errors, 0 skipped | 39 tests, 0 failures | baseline 이후 다른 feature가 추가한 테스트 포함. 이 feature 신규 6건 |
| coverage (overall) | skipped | — | skipped | jacoco XML 리포트 미활성 (`enable reports.xml.required in build.gradle`) |
| coverage (changed lines) | skipped | — | — | 같은 이유. `check-new-code-coverage.sh`가 `skipped` 처리 (validator 절차상 허용) |
| archunit | skipped | — | skipped | 플러그인 미설정 |
| checkstyle | skipped | — | skipped | 플러그인 미설정 |
| spotbugs | skipped | — | skipped | 플러그인 미설정 |
| mutation | skipped | — | skipped | 플러그인 미설정 |

## Baseline delta
- unit failures: 0 → 0 (same). 회귀 없음.
- unit tests: 39 → 77 (더 많음). 이 feature가 6건 추가, 나머지는 baseline 캡처 이후 다른 feature 몫.
- 나머지 게이트: skipped → skipped (same).

## Coverage detail
측정값은 없다 (jacoco XML 미활성). 수치는 지어내지 않는다. 정성 확인만 남긴다.
- 변경된 `src/main` 라인은 `DataInitializer.initData()`의 가드 분기(`count()`, 조건, `log.info`, `return`)와 `@Slf4j`뿐이다.
- 가드 true 경로는 AC-002·003·004·005·007 테스트가, false 경로(빈 저장소)는 AC-001 테스트가 실행한다.
- 변경 라인 95% 목표의 실측 확인은 jacoco XML 활성화 이후로 미뤄진다 (Gap 아님, 인프라 후속 작업).

## Top failing items
- (없음)

## Gaps
- (없음 — `Gap-NNN` 없음)

## Traceability
See `07a-traceability.md`. Uncovered ACs: none. AC-006은 waiver로 게이트 검증.

- **harness 이슈 (이 feature 범위 밖):** `.claude/scripts/traceability.sh`가 feature 구분 없이 태그를 집계해, 다른 feature와 AC 번호가 겹치면 거짓 `covered`를 낸다. 이번에도 AC-006이 거짓 `covered`로 나왔다. 그래서 `07a-traceability.md`는 `DataInitializerTest`를 직접 읽어 수작업으로 작성했다. 스크립트 수정은 별도 작업으로 다뤄야 한다.

## Waivers
- traceability (AC-006) waived — see `adr/ADR-002-ac006-verified-by-unit-gate.md` — rationale: AC-006은 회귀 게이트 기준이라 전용 테스트가 불가능하고, `03-design.md`가 plan 단계에서 이미 `unit` 게이트로 검증하기로 정했다. 다른 feature 테스트에 태그를 붙이는 가짜 커버리지는 만들지 않는다.

## Process notes
- 05 로그와 `.tdd-state.json`의 `red_at` 값은 처음에 실측이 아니라 추정으로 적혀 있었고 미래 시각이었다. 이 validate 단계에서 실측 근거로 정정했다 (T-001 10:00:38Z, T-002 약 10:02Z 근사값).

## Recommended next action
`/review`
