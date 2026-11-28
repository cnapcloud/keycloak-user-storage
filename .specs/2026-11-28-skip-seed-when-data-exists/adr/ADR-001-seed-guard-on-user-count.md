# ADR-001: 시드 적재 여부를 "저장된 사용자 수"로 판단한다

- Status: accepted
- Date: 2026-11-28
- Feature: 2026-11-28-skip-seed-when-data-exists

## Context
`01-spec.md`는 저장소에 사용자가 이미 있으면 시드를 적재하지 않기를 요구한다(AC-002~005).
현재 시드 적재는 `DataInitializer.initData()`(`@PostConstruct`)가 기동 때마다 무조건 수행하며,
`user-data.json`의 각 사용자를 고정 규칙의 id로 `save()`한다. 같은 id면 기존 행을 덮어쓴다.
요청은 판정 기준으로 `userRepository.count() > 0`을 명시했다(Assumptions).
`initData()`가 실행되는 시점에는 DataSource가 이미 열렸고 `ddl-auto: update`가 테이블을 만든 뒤라서,
H2 파일은 첫 기동에도 존재한다.

## Decision
`initData()` 맨 앞에서 `userRepository.count() > 0`이면 로그 한 줄을 남기고 즉시 반환한다.
사용자와 자격 증명 적재는 모두 그 뒤에서만 일어난다. 설정 프로퍼티나 프로파일은 추가하지 않는다.

## Alternatives considered
- DB 파일 존재 여부로 판단 — `initData()` 시점에는 첫 기동에도 파일이 이미 있어 항상 참이다. 첫 기동에서도 시드가 건너뛰어진다 — 기각.
- 사용자별 `existsById` 후 없는 것만 적재 — 삭제한 시드 사용자가 재기동마다 되살아나 AC-005를 위반한다. 부분 보충은 Non-Goals에도 있다 — 기각.
- 설정 프로퍼티(`app.seed.enabled` 등)나 `@Profile`로 on/off — 요청에 없는 새 설정면과 동작이다. 메모리 모드는 가드만으로 동작이 같다 — 기각.
- Spring `sql.init`/`data.sql` 방식으로 전환 — 시드 로직과 파일 형식을 바꾸는 큰 변경이다 — 기각.

## Consequences
- Positive: 변경이 `initData()` 한 곳에 모이고, 메모리 모드(빈 저장소)에서는 동작이 그대로다.
- Negative / follow-up: 사용자를 전부 삭제하고 재기동하면 시드가 다시 들어간다. 요청이 허용한 동작이며 Non-Goals에 기록돼 있다.
  사용자는 있으나 자격 증명이 없는 부분 상태는 복구하지 않는다(Non-Goals).
- Gates affected: none.
