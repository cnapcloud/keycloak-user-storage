# ADR-002: AC-006은 전용 테스트 대신 `unit` 게이트 결과로 검증한다 (traceability waiver)

- Status: accepted
- Date: 2026-11-28
- Feature: 2026-11-28-skip-seed-when-data-exists

## Context
AC-006은 "이 변경 후 기존 통합 테스트 스위트가 실행되면 baseline 대비 새로운 테스트 실패가 없다"이다.
행위가 아니라 회귀 게이트 기준이라, 이 AC를 직접 단언하는 `@Test`를 쓸 수 없다.
`03-design.md`의 Test strategy는 plan 단계에서 이미 "AC-006은 코드가 아니라 `/validate`의 `unit` 게이트 결과로 확인한다"고 정했다.
validator 규칙은 `@Tag`된 테스트가 0개인 AC를 `MISSING`(FAIL)으로 본다.
또한 `traceability.sh`는 feature별로 필터링하지 않아, 다른 feature의 `@Tag("AC-006")` 테스트를 이번 AC-006의 커버리지로 잘못 집계한다.

## Decision
AC-006의 근거는 `build/harness-summary.json`의 `unit` 게이트(전체 스위트 실패 0건, baseline 대비 회귀 없음)로 한다.
이 AC에는 전용 테스트를 만들지 않고, 다른 feature 테스트에 이 feature의 태그를 붙이지도 않는다.
`07a-traceability.md`에서는 AC-006을 `gate-verified (waiver ADR-002)`로 표기한다.

## Alternatives considered
- 기존 통합 테스트에 `@Tag("AC-006")`을 붙임 — 테스트가 AC를 실제로 단언하지 않는데 매트릭스만 `covered`가 된다. 가짜 커버리지 — 기각.
- 의미 없는 테스트를 추가해 태그만 채움 — 같은 이유로 기각.
- `01-spec.md`에서 AC-006을 제거하고 Non-Goals/게이트 기준으로 옮김 — 승인된 스펙을 사후에 고치는 일이라 spec-review를 다시 거쳐야 한다. 이 feature 범위에서는 과함 — 기각.
- verdict를 FAIL로 두고 gap task를 만듦 — gap task가 쓸 수 있는 의미 있는 테스트가 없다 — 기각.

## Consequences
- Positive: traceability가 실제 테스트 근거만 반영한다.
- Negative / follow-up: validator의 "AC에 테스트 0개 = FAIL" 규칙에 대한 예외가 한 건 생긴다. `/review`에서 이 waiver를 확인한다.
  `traceability.sh`가 feature별로 필터링하지 않는 문제는 harness 쪽 후속 과제다 (이 feature 범위 밖).
- Gates affected: traceability (AC-006 한정 waiver).
