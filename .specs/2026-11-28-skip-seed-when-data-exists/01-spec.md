# Spec: 2026-11-28-skip-seed-when-data-exists — 저장소에 사용자가 이미 있으면 시드 적재 생략

> Owner: `spec-author` · Phase 1 · Template: `.claude/templates/spec.template.md`
>
> **No invention.** 요청 · 대화 · 코드에 없는 것은 `Q-NNN`으로 남긴다.

## Source
- Origin: 사용자 요청 (이 세션)
- Reference: `src/main/java/com/keycloak/userstorage/DataInitializer.java` (`initData()`), `src/main/resources/application.yml` (`spring.datasource.url`)
- Snapshot date: 2026-11-28
- Snapshot summary:
  > DataInitializer.initData()에 시드 skip 가드 추가: userRepository.count() > 0 이면 user-data.json 시드를
  > 건너뛴다. 목적은 H2를 file 모드(jdbc:h2:file:...)로 쓸 때 재시작해도 사용자 변경/삭제가 유지되게 하는 것.
  > 메모리 모드(기본, 통합 테스트 38케이스)는 빈 DB로 시작하므로 동작 불변이어야 한다. 모든 사용자를
  > 삭제한 뒤 재시작하면 다시 시드되는 것은 허용.
- 확인된 사실 (코드):
  - 현재 `initData()`는 기동 시마다 무조건 실행되어, `user-data.json`의 각 사용자를 고정 규칙의 id로 저장하고
    같은 id로 자격 증명(credential)도 함께 저장한다. 기존 데이터 유무를 확인하지 않는다.
  - 같은 id로 다시 저장하면 기존 사용자의 속성과 생성일이 시드 값으로 덮어써진다.
  - 기본 설정(`application.yml`)은 메모리 DB이므로 기동 시 저장소가 항상 비어 있다.

## Goal
저장소에 이미 사용자가 있는 상태로 서비스가 기동되면 시드 데이터를 다시 적재하지 않아, 파일 기반 DB를 쓸 때
재시작 후에도 사용자 변경과 삭제가 유지된다. 저장소가 비어 있는 기동(메모리 DB 기본값 포함)의 동작은 지금과 같다.

## Acceptance Criteria
EARS-lite. AC 하나당 조건 하나 · 결과 하나. id 불변.

- AC-001: When 서비스가 기동하는 시점에 저장소에 사용자가 하나도 없으면, the system shall 시드 데이터셋의 모든 사용자를 적재한다.
- AC-002: When 서비스가 기동하는 시점에 저장소에 사용자가 하나 이상 있으면, the system shall 시드 사용자를 하나도 추가하지 않는다.
- AC-003: When 서비스가 기동하는 시점에 저장소에 사용자가 하나 이상 있으면, the system shall 시드 자격 증명을 하나도 추가하거나 덮어쓰지 않는다.
- AC-004: When 서비스가 기동하는 시점에 저장소에 사용자가 하나 이상 있으면, the system shall 기존 사용자의 저장된 값(속성 · 생성일 포함)을 변경하지 않는다.
- AC-005: If 시드 사용자가 삭제된 뒤 다른 사용자가 하나 이상 남은 채로 서비스가 재기동되면, then the system shall 삭제된 시드 사용자를 다시 만들지 않는다.
- AC-006: When 이 변경 후 기존 통합 테스트 스위트가 실행되면, the system shall 변경 전 기준선(`.specs/_baseline.json`) 대비 새로운 테스트 실패를 보고하지 않는다.
- AC-007: When 서비스가 기동하는 시점에 저장소에 사용자가 하나 이상 있어 시드 적재를 건너뛰면, the system shall 시드 적재를 건너뛰었음을 알리는 정보 수준 로그를 한 줄 남긴다.

USP 계약: 엔드포인트 변경 없음.

## Domain Entities and Relationships
> 비즈니스 언어. 클래스/테이블/ORM 이름 금지.

- **시드 데이터셋** — 서비스 기동 시 미리 적재되는 초기 사용자 목록과 그 사용자들의 초기 자격 증명.
- **저장소** — 사용자와 자격 증명이 보관되는 곳. 메모리 방식이면 기동마다 비어 있고, 파일 방식이면 이전 실행의 내용이 남아 있다.
- **시드 데이터셋 1..\* 시드 사용자 1..1 자격 증명** — 시드 사용자마다 자격 증명이 하나 함께 적재된다 (코드 확인).

## Data Impact
- `User` / `USER_ATTRIBUTES` / `CredentialData` 스키마 변경: **없음**.
- 시드 파일(`user-data.json`, `credential-data.json`) 변경: **없음**.
- 변경 범위: 기동 시 시드 적재 여부 판단 조건.
- 다른 엔드포인트와 공유: 없음 (엔드포인트 동작 불변).

## Non-Goals
- H2 파일 모드로의 전환 자체 (URL 설정, 프로파일, 환경변수, Makefile 타깃, `.gitignore`의 데이터 파일 항목, Docker 볼륨).
- 저장소에 일부 시드 사용자만 있는 경우의 보충 적재 (부분 동기화).
- 사용자가 전부 삭제된 뒤의 재기동에서 시드를 막는 별도 표식(marker). 이 경우 재적재는 허용된다 (요청).
- 여러 인스턴스가 같은 파일을 동시에 기동하는 경우의 경쟁 조건.
- 시드 사용자 구성 · `user-data.json` · `credential-data.json` 내용 변경.

## Glossary
- **시드 데이터셋** — `user-data.json` + `credential-data.json`으로 정의되는 기동 시 초기 적재 대상.
- **메모리 모드 / 파일 모드** — H2 연결 URL이 `mem` 인지 `file` 인지에 따른 저장소 지속성 차이.

## Assumptions
> 사용자/소스가 명시한 것만.
- "저장소에 데이터가 있다"의 판정 기준은 사용자가 1명 이상 존재하는지이다 (요청: `userRepository.count() > 0`).
- 모든 사용자를 삭제한 뒤 재기동하면 시드가 다시 적재되는 것은 허용된다 (요청).
- 메모리 모드는 기동 시 항상 빈 저장소이며 동작이 변하지 않아야 한다 (요청).

## Open Questions
> 모든 불확실성. 기본값을 고르지 않는다.

- (없음)

## Resolved Questions
> 사용자 답변 verbatim + 시각.
- Q-001 (2026-11-28): **(A)** — 시드를 건너뛸 때 정보 로그 한 줄을 남긴다 → AC-007.
  사용자는 옵션을 직접 고르지 않고 "끝까지 진행해"로 진행을 위임했다. 에이전트가 제시했던 (A)를 적용했고,
  다른 선택을 원하면 AC-007만 제거/수정하면 된다 (다른 AC에 영향 없음).

## Sign-off
- [x] 모든 AC atomic + 테스트 가능.
- [x] 모든 `Q-NNN` resolved 또는 근거와 함께 deferred. (Q-001 Resolved)
- [x] Source 기록됨.
- [x] 사용자 리뷰: 2026-11-28 — "끝까지 진행해" 지시로 진행 승인 (스펙 본문을 개별 검토한 것은 아님).
