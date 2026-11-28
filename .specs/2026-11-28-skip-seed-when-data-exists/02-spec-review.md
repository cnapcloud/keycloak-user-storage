# Spec Review: 2026-11-28-skip-seed-when-data-exists

> Owner: `spec-author` (review hat) · Phase 2 · Template: `.claude/templates/spec-review.template.md`

## Verdict
**PASS** — 체크리스트 전 항목 `pass`/`n/a`. `## Open Questions` 비어 있음 (Q-001 Resolved). AC 7개 모두 EARS-lite · atomic · 테스트 가능.

## Summary
- acs_total: 7
- acs_failed: 0
- open_questions: 0
- next_command: `/plan`

## Checklist results
> `.claude/checklists/spec-review.md`

| # | Item | Result | Rationale |
|---|------|--------|-----------|
| 1 | Source + snapshot date | pass | Origin/Reference/Snapshot date(2026-11-28)/요청 원문/코드로 확인한 사실 기록 |
| 2 | Goal = 1문단 user-visible, no impl | pass | "재시작 후 사용자 변경과 삭제가 유지됨", 저장소가 비면 동작 불변. 구현 언어 없음 |
| 3 | Non-Goals 명시 | pass | 파일 모드 전환 인프라 · 부분 보충 · 재시드 방지 표식 · 동시 기동 경쟁 · 시드 내용 변경 |
| 4 | 모든 AC EARS-lite | pass | AC-001~004·006·007 event-driven, AC-005 unwanted(If/then) |
| 5 | 모든 AC atomic | pass | AC-002(사용자 추가 안 함) / AC-003(자격 증명 안 건드림) / AC-004(기존 값 불변) / AC-007(로그)로 분리 — 각 조건 1개 · 결과 1개 |
| 6 | 모든 AC 테스트 가능 | pass | AC-001=빈 저장소 기동 후 시드 전원 존재, AC-002=기동 후 사용자 수 불변, AC-003=자격 증명 불변, AC-004=수정한 속성 유지, AC-005=삭제한 사용자 부재, AC-006=baseline 대비 회귀 0, AC-007=INFO 로그 1줄 캡처 |
| 7 | AC id AC-NNN 순차 · 재사용 없음 | pass | AC-001~007 |
| 8 | AC에 구현 언어 없음 | pass | 클래스/메서드/테이블/라이브러리명 없음. AC-006의 `.specs/_baseline.json`과 AC-007의 "정보 수준 로그"는 harness 기준선과 관측 가능한 출력이며 이전 feature에서도 같은 형태로 통과 |
| 9 | USP 계약 엔드포인트 참조 | n/a | 엔드포인트 변경 없음 (스펙에 "엔드포인트 변경 없음" 명시) |
| 10 | 개념 엔티티 + 관계(cardinality) 비즈니스 언어 | pass | 시드 데이터셋 / 저장소 / 시드 데이터셋 1..\* 시드 사용자 1..1 자격 증명 |
| 11 | `User`/`USER_ATTRIBUTES`/`CredentialData` 데이터 영향 명시 | pass | "스키마 변경 없음", 시드 파일 변경 없음, 변경 범위 = 적재 여부 판단 |
| 12 | attributes null-safety / PATCH 시맨틱 | n/a | 속성 쓰기 · PATCH 경로 변경 없음. 기존 사용자 속성 불변(AC-004)만 규정 |
| 13 | 모든 NFR 구체 수치 or Q-NNN | n/a | NFR 없음 |
| 14 | Assumptions = user/source 발화만 | pass | 3건 모두 요청 문장에서 유래 (`count() > 0` 판정, 전부 삭제 시 재시드 허용, 메모리 모드 불변) |
| 15 | 모든 불확실성 = Q-NNN (why + options) | pass | Q-001 why + 후보 (A)/(B) 포함, Resolved |
| 16 | Open Questions 비었거나 전부 deferred | pass | `## Open Questions` = "(없음)" |
| 17 | Verdict 라인 존재 | pass | 이 문서 상단 |
| 18 | FAIL이면 각 required edit이 line + 대체문 명시 | n/a | verdict PASS |

## Required edits (one per `fail`)
- (없음)

## Non-blocking observations
- AC-001은 사용자 적재만 규정하고 빈 저장소에서의 자격 증명 적재는 명시하지 않는다. 이 동작은 변경 전과 같고
  AC-006(기존 통합 테스트 무회귀)으로 보호되므로 PASS를 막지 않는다. `/plan`에서 AC-001 테스트가 자격 증명 존재도
  함께 확인하면 충분하다.
- Q-001 해소는 사용자의 옵션 선택이 아니라 "끝까지 진행해" 위임에 따른 (A) 적용이다. (B)를 원하면 AC-007만 제거하면 되고
  다른 AC에는 영향이 없다.

## New open questions raised by this review
- (없음)

## Sign-off
- [x] 모든 checklist 항목이 `pass` 또는 `n/a`.
- [x] `01-spec.md`의 `## Open Questions`가 비었음.
- [x] 사용자 리뷰: 2026-11-28 — "끝까지 진행해" 지시로 진행 승인 (개별 검토는 아님).
