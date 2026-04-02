# Step4 정책/기획 업데이트

## 0. 문서 목적
본 문서는 `prompt/step4/1_answer.md`를 기준으로 다음 3가지 이슈를 운영 가능한 수준으로 보완 정의한다.

1. `ReviewDetail` 화면에서 승인 권한 사용자의 `Approve / Reject` 버튼 노출 정책
2. 사용자 권한 중복 등록 방지 정책
3. `Help / Guide` 메뉴 및 사용자 가이드 화면 정의

본 문서는 기능 명세, 화면 정책, 권한 정책, 데이터 무결성, 사용자 흐름, FE/BE 협업 기준을 함께 포함한다.

---

## 1. 수정 반영된 기능 명세서

## 1.1 ReviewDetail 버튼 노출 정책

### 1.1.1 기능 목적
- 리뷰 상세 화면에서 사용자가 현재 요청에 대해 어떤 액션을 수행할 수 있는지 즉시 판단할 수 있어야 한다.
- 승인 권한이 있는 사용자는 `ReviewDetail`에서도 승인/반려를 수행하거나 최소한 해당 액션 가능 여부를 확인할 수 있어야 한다.
- 버튼 노출/비노출/비활성화는 단순 UI 취향이 아니라 권한, 상태, 자기 승인 금지, 처리 완료 여부를 반영해야 한다.

### 1.1.2 적용 화면
- `Reviews > Review Detail`
- `Approvals > Approval Detail`

### 1.1.3 버튼 종류
- `Approve`
- `Reject`

### 1.1.4 ReviewDetail 내 버튼 노출 기본 원칙
1. `ReviewDetail`은 조회 전용 화면이 아니라 승인 가능 사용자의 경우 승인 액션 진입점 역할을 겸한다.
2. 단, 실제 승인/반려 처리 가능 여부는 서버가 최종 판단한다.
3. 권한이 있어도 처리 불가 상태면 버튼은 숨기지 않고 `disabled + 사유 안내`를 기본 정책으로 한다.
4. 권한이 전혀 없으면 버튼은 노출하지 않는다.

### 1.1.5 Approve / Reject 버튼 노출 조건

| 조건 | Approve | Reject | 비고 |
|---|---|---|---|
| `APPROVER` 또는 승인 가능 `ADMIN` 역할 보유 | 노출 가능 | 노출 가능 | 기본 전제 |
| 대상 프로젝트 접근 권한 보유 | 필요 | 필요 | Resource 조건 |
| 대상 DB Environment 접근 권한 보유 | 필요 | 필요 | Resource 조건 |
| 상태가 `REVIEWED` | 활성화 가능 | 활성화 가능 | 승인 대기 상태 |
| 상태가 `REQUESTED`, `IN_REVIEW`, `CHANGES_REQUESTED` | 비활성화 | 비활성화 | 리뷰 미완료 |
| 상태가 `APPROVED`, `REJECTED`, `GENERATED`, `APPLIED`, `FAILED` | 비활성화 | 비활성화 | 이미 처리됨 |
| 자기 승인 금지 대상 | 비활성화 | 활성화 가능 | 기본안 |
| 권한 없음 | 미노출 | 미노출 | 조회만 허용 가능 |

### 1.1.6 작성자와 리뷰어/승인자 동일 시 처리 정책

| 관계 | 정책 |
|---|---|
| 작성자 = 승인자 | `Approve` 금지 |
| 작성자 = 승인자 | `Reject` 허용 |
| 작성자 = 리뷰어 | 허용 여부는 조직 정책 선택 가능하나 MVP 기본안은 `허용` |
| 작성자 = 리뷰어 = 승인자 | `Approve` 금지, `Reject`만 허용 가능 |

정책 근거:
- 핵심 통제 대상은 `자기 승인 금지`다.
- 리뷰는 검토 의견 수준이므로 조직 상황에 따라 동일인이 수행할 수 있으나, 최종 승인과는 분리한다.

### 1.1.7 이미 처리된 요청의 버튼 정책

| 상태 | 버튼 정책 | 사용자 안내 |
|---|---|---|
| `APPROVED` | Approve/Reject 비활성화 | `이미 승인된 요청입니다.` |
| `REJECTED` | Approve/Reject 비활성화 | `이미 반려된 요청입니다.` |
| `GENERATED` | Approve/Reject 비활성화 | `승인 후 migration이 생성된 요청입니다. 상태를 되돌릴 수 없습니다.` |
| `APPLIED` | Approve/Reject 비활성화 | `실행 완료 요청은 승인 상태를 변경할 수 없습니다.` |
| `FAILED` | Approve/Reject 비활성화 | `실행 이력이 존재하므로 승인 상태를 변경할 수 없습니다.` |

### 1.1.8 ReviewDetail 진입 시 권한 판단 기준
- 화면 진입 권한:
    - `Reviewer`, `Approver`, `Admin`
    - 대상 프로젝트/환경 조회 권한 보유자
- 버튼 노출 권한:
    - `Approver` 또는 승인 가능 `Admin`
    - 대상 프로젝트/환경에 대한 승인 Resource 권한 포함

정리:
- `ReviewDetail 접근 권한`과 `Approve/Reject 수행 권한`은 분리한다.
- 즉, 상세를 볼 수 있다고 버튼이 무조건 보이면 안 되고, 승인 권한이 있을 때만 보인다.

### 1.1.9 정상 흐름
1. 사용자가 `Reviews` 목록에서 `Review Detail` 진입
2. 시스템이 조회 권한 확인
3. 화면 로딩 시 API 응답으로 `canApprove`, `canReject`, `actionBlockedReason` 판단값 수신
4. 권한 있고 상태가 `REVIEWED`면 버튼 활성화
5. 자기 승인 금지면 `Approve` disabled, `Reject` enabled
6. 처리 후 상태 변경 및 버튼 비활성화 갱신

### 1.1.10 예외 흐름

| 상황 | 처리 |
|---|---|
| 조회 권한 없음 | 상세 화면 진입 차단, 403 |
| 승인 권한 없음 | 버튼 미노출 |
| 상태 변경으로 처리 불가 | 버튼 disabled, 사유 문구 노출 |
| 다른 사용자가 선처리 | 처리 API 실패, 최신 상태 재조회 |

---

## 1.2 권한 중복 등록 방지 정책

### 1.2.1 기능 목적
- 동일 사용자에게 동일 권한이 여러 번 등록되어 권한 판단, 화면 표시, 운영 관리가 왜곡되는 문제를 방지한다.
- 권한은 누적 기록이 아니라 현재 유효한 권한 상태를 표현해야 하므로 동일 범위의 중복 active 권한은 허용하지 않는다.

### 1.2.2 중복 판단 기준
다음 4개 조합이 모두 같으면 동일 권한으로 간주한다.

- `user_id`
- `project_id`
- `environment_id`
- `permission_level`

정리:
- `environment_id`가 `null`이면 프로젝트 단위 권한으로 간주
- `environment_id`가 값이면 환경 단위 권한으로 간주

### 1.2.3 중복 등록 시 처리 방식
- 정책 선택: `저장 차단`
- 이유:
    - 자동 업데이트는 사용자가 신규 추가를 의도했는지 수정 의도였는지 모호함
    - 무시는 사용자가 저장 성공 여부를 오해할 수 있음
    - 차단이 가장 명확하고 감사에 유리함

### 1.2.4 중복 등록 처리 메시지
- 프로젝트 단위 권한 중복:
    - `동일 사용자에게 동일 프로젝트 권한이 이미 등록되어 있습니다. 기존 권한을 수정하거나 삭제 후 다시 시도해 주세요.`
- 환경 단위 권한 중복:
    - `동일 사용자에게 동일 DB Environment 권한이 이미 등록되어 있습니다. 기존 권한을 수정하거나 삭제 후 다시 시도해 주세요.`

### 1.2.5 중복 검증 시점

| 레벨 | 검증 시점 | 처리 |
|---|---|---|
| UI | 사용자/프로젝트/환경/권한 선택 직후 또는 저장 직전 | 사전 경고 |
| API | 저장 요청 수신 직후, DB 저장 전 | 최종 차단 |
| DB | Unique 제약 또는 partial unique 전략 | 최종 무결성 보장 |

### 1.2.6 논리 삭제 데이터 포함 여부
- 기본 정책: `USE_YN='Y'` 데이터만 중복 대상으로 본다.
- 즉, 삭제된 권한은 재등록 가능하다.
- 단, 감사상 동일 권한이 과거에 삭제되었다는 이력은 유지한다.

### 1.2.7 권한 수정 시 정책
- 기존 권한을 변경할 경우:
    - 수정 대상 본인 레코드 제외 후 중복 검사
- 예:
    - 같은 row를 그대로 저장하는 것은 허용
    - 다른 row와 충돌하면 저장 차단

### 1.2.8 정상 흐름
1. Admin이 사용자 권한 관리 화면 진입
2. 사용자/프로젝트/환경/권한 선택
3. UI가 현재 활성 권한 목록 기준 사전 중복 확인
4. 중복 없으면 저장 버튼 활성화
5. API 저장 시 서버가 다시 중복 검증
6. 저장 성공

### 1.2.9 예외 흐름
1. 사용자가 동일 조합으로 저장 시도
2. UI에서 중복 경고 표시
3. 그래도 저장 요청 시 API에서 409 또는 business validation으로 차단
4. 화면은 해당 필드 주변에 중복 메시지 표시

---

## 1.3 Help / Guide 메뉴 기능 정의

### 1.3.1 기능 목적
- 초보 사용자도 서비스의 주요 흐름을 화면 순서대로 따라할 수 있어야 한다.
- 운영자, 개발자, 승인자가 각자 필요한 작업을 빠르게 이해하도록 지원한다.

### 1.3.2 메뉴 위치
- 좌측 사이드바 하단 고정 메뉴
- 메뉴명: `Help`
- 아이콘 또는 라벨로 다른 업무 메뉴와 구분

배치 이유:
- 자주 사용하는 업무 메뉴와는 분리
- 필요 시 언제든 참고 가능한 공통 지원 메뉴라는 성격을 강조

### 1.3.3 화면 구조
- 기본안: `단일 페이지 + 섹션 앵커 구조`
- 상단: 역할 선택 탭 또는 빠른 이동 링크
- 본문: 업무 단계별 섹션

추천 구조:
1. 시작하기
2. 프로젝트 생성
3. DB Environment 설정
4. 변경 요청 등록
5. 리뷰 프로세스
6. 승인 프로세스
7. 실행 및 이력 확인
8. 자주 발생하는 오류와 해결 방법

### 1.3.4 대상 사용자 구분
- 단일 페이지 내 역할별 안내 블록 제공
- 별도 페이지 분리는 MVP에서 불필요

역할 구분:
- 개발자: 변경 요청 등록 중심
- 운영자: DB Environment, 실행, 이력 중심
- 승인자: 리뷰/승인 흐름 중심

### 1.3.5 포함해야 할 콘텐츠

#### A. 프로젝트 생성 방법
- 어디에서 생성하는지
- 필수 입력값이 무엇인지
- 생성 후 어떤 목록에 노출되는지

#### B. DB Environment 설정 방법
- 어떤 접속 정보를 입력해야 하는지
- `Test Connection` 버튼 의미
- 중복 환경 생성 제한 기준
- 삭제가 실제 DB 삭제가 아님을 명시

#### C. 변경 요청 등록 방법
- 필수 항목
- SQL 검증 실패 시 어디를 봐야 하는지
- 저장 vs 제출 차이

#### D. 리뷰 및 승인 프로세스
- 리뷰어가 무엇을 확인하는지
- 승인자는 언제 승인/반려할 수 있는지
- 자기 승인 금지 원칙

#### E. 실행 및 이력 확인 방법
- 승인 후 migration 실행 흐름
- 성공/실패/RUNNING 상태 의미
- 실패 시 어디서 에러를 확인하는지

### 1.3.6 콘텐츠 작성 원칙
1. 초보자도 따라 할 수 있게 단계형 문장 사용
2. 추상 설명보다 화면 기준 행동 중심으로 작성
3. 정책상 주의점은 경고 박스로 표시
4. 역할별 주의점은 별도 섹션으로 분리

---

## 2. 화면 정책 정의서

## 2.1 ReviewDetail 화면 정책

### 버튼 위치
- 상세 헤더 우측 액션 영역
- 배치 순서:
    - `Back`
    - `Approve`
    - `Reject`

### 버튼 상태 정책

| 조건 | Approve | Reject |
|---|---|---|
| 승인 권한 있음 + 상태 `REVIEWED` + 자기 승인 아님 | 활성화 | 활성화 |
| 승인 권한 있음 + 상태 `REVIEWED` + 자기 승인 | 비활성화 | 활성화 |
| 승인 권한 있음 + 이미 처리됨 | 비활성화 | 비활성화 |
| 승인 권한 없음 | 미노출 | 미노출 |

### 상태 안내 문구
- `Approve` 비활성화 시:
    - `You cannot approve your own request.`
    - 또는 `Only REVIEWED requests can be approved.`
- 이미 처리됨:
    - `This request has already been processed.`

## 2.2 권한 중복 입력 방지 UX

### 화면 정책
- 권한 등록 폼 하단에 현재 활성 권한 목록 제공
- 사용자/프로젝트/환경/권한 선택 후 저장 직전에 중복 여부 점검
- 중복이면:
    - 저장 버튼 비활성화 가능
    - 또는 저장 시도 시 inline error 출력

### 에러 노출 위치
- `project`
- `environment`
- `permissionLevel`
  각 필드 하단에 공통 메시지 표시

### 사용자 행동 유도
- 메시지 하단에 다음 액션 안내:
    - `기존 권한 수정`
    - `기존 권한 삭제 후 재등록`

## 2.3 Help 페이지 UI 구조

### 구조
- 상단 소개 영역
- 역할별 빠른 이동 링크
- 섹션형 본문
- 우측 또는 상단 고정 목차

### 섹션 예시
1. `Getting Started`
2. `Create Project`
3. `Configure DB Environment`
4. `Create Change Request`
5. `Review Request`
6. `Approve or Reject`
7. `Run Migration`
8. `Check Executions`
9. `Troubleshooting`

### 인터랙션
- 섹션 앵커 이동
- 접기/펼치기 optional
- 정적 콘텐츠 우선

---

## 3. 권한 정책 정의서

## 3.1 승인/반려 수행 가능 사용자

### 역할 기준
- `APPROVER`
- 승인 가능 범위를 가진 `ADMIN`

### Resource 기준
- 대상 `Project` 접근 권한
- 대상 `DB Environment` 접근 권한
- 승인 액션 수행 권한

정책:
- Role만 맞아도 안 되고 Resource 범위가 맞아야 한다.

## 3.2 작성자와 승인자의 관계 정책

| 관계 | Approve | Reject | 비고 |
|---|---|---|---|
| 작성자 = 승인자 | 금지 | 허용 | 기본안 |
| 작성자 != 승인자 | 허용 | 허용 | 정상 |

## 3.3 권한 체크 시점

| 시점 | 체크 내용 |
|---|---|
| 목록 조회 | 해당 메뉴 조회 권한 |
| 상세 조회 | 대상 리소스 조회 권한 |
| 버튼 노출 | 승인 수행 가능 권한 |
| 승인/반려 API 호출 | 역할 + 리소스 + 상태 + 자기 승인 금지 |

## 3.4 ReviewDetail 버튼 노출 판단 기준
FE가 자체 계산하지 않고 서버가 내려준 값을 우선 사용한다.

필수 응답 필드 예시:
- `canApprove`
- `canReject`
- `actionBlockedReason`
- `isSelfApprovalTarget`
- `isAlreadyProcessed`

---

## 4. 데이터 무결성 정책

## 4.1 권한 중복 방지 unique 기준

### 활성 데이터 기준 unique
- `(user_id, project_id, environment_id, permission_level, use_yn='Y')`

DB 구현 기본안:
1. partial unique index 지원 시 partial unique
2. 미지원 시 `use_yn` 포함 복합 unique + 애플리케이션 정책 보정

## 4.2 논리 삭제 정책과 중복 관계
- `USE_YN='N'` 권한은 중복으로 보지 않음
- 단, 같은 권한을 다시 등록할 수 있음
- 재등록 시 새 레코드 생성

## 4.3 승인 상태 무결성
- `REVIEWED` 상태만 승인/반려 가능
- 승인/반려 후 동일 요청 재처리 금지
- 실행 이력 생성 후 승인 상태 역변경 금지

---

## 5. 사용자 흐름도

## 5.1 ReviewDetail 진입 -> 버튼 노출 -> 승인/반려
1. 사용자가 Reviews 목록 진입
2. `Review Detail` 클릭
3. 서버가 조회 권한 확인
4. 상세 API가 요청 데이터 + 액션 권한 필드 반환
5. FE가 버튼 노출/비활성화 상태 렌더링
6. 사용자가 `Approve` 또는 `Reject` 선택
7. 서버가 다시 권한/상태/자기 승인 금지 검증
8. 성공 시 상태 갱신, 버튼 비활성화, 이력 반영

## 5.2 권한 설정 -> 중복 입력 시 처리 흐름
1. Admin이 권한 관리 화면 진입
2. 사용자/프로젝트/환경/권한 선택
3. UI가 현재 활성 권한과 비교
4. 중복 발견 시 저장 전 경고
5. 사용자가 저장 시도
6. API가 최종 중복 검증
7. 중복이면 저장 차단 및 필드 에러 반환

## 5.3 Help 메뉴 진입 -> 가이드 탐색 흐름
1. 사용자가 좌측 사이드바 `Help` 클릭
2. Help 페이지 진입
3. 상단 역할별 빠른 이동 링크 선택
4. 해당 섹션으로 스크롤 이동
5. 단계별 가이드를 따라 실제 메뉴로 이동

---

## 6. Help 페이지 콘텐츠 구조

## 6.1 페이지 개요
- 제목: `How to Use DMS`
- 부제: `프로젝트 등록부터 실행 이력 확인까지 단계별로 안내합니다.`

## 6.2 섹션 상세

### 1. Getting Started
- 서비스에서 할 수 있는 일
- 각 역할 설명
- 처음 해야 할 일

### 2. Create Project
- 메뉴 이동 경로
- 입력 항목 설명
- 저장 후 확인 방법

### 3. Configure DB Environment
- 필드별 입력 설명
- Test Connection 사용법
- 중복 생성 불가 규칙
- 삭제가 실제 DB 삭제가 아님을 강조

### 4. Create Change Request
- Draft와 Submit 차이
- SQL 검증 실패 시 수정 방법
- 필드별 오류가 어디 표시되는지 설명

### 5. Review Process
- 리뷰어가 확인해야 할 체크포인트
- Review Detail에서 확인 가능한 정보

### 6. Approval Process
- 언제 Approve/Reject 버튼이 보이는지
- 반려 사유 입력 규칙
- 자기 승인 금지 안내

### 7. Run Migration
- 승인 후 실행 흐름
- 실행 버튼 사용 시 주의점
- 운영 환경 자동 실행 제한 안내

### 8. Check Execution History
- 상태 필터 방법
- 실패 에러 메시지 확인 방법
- Dashboard 차트 읽는 방법

### 9. Troubleshooting
- 권한이 없을 때
- 승인 버튼이 보이지 않을 때
- 권한 중복 등록이 안 될 때
- DB Connection Test 실패 시

---

## 7. API 수정/추가 초안

## 7.1 Review Detail 응답 필드 보강

### `GET /api/reviews/{changeRequestId}`

추가 필드:
```json
{
  "success": true,
  "data": {
    "changeRequestId": 100,
    "status": "REVIEWED",
    "canApprove": true,
    "canReject": true,
    "isSelfApprovalTarget": false,
    "isAlreadyProcessed": false,
    "actionBlockedReason": null
  }
}
```

목적:
- FE가 버튼 노출/비활성화 정책을 서버 기준으로 일관되게 반영

## 7.2 권한 중복 검증 API 정책

### 저장 API
- `POST /api/users/{userId}/permissions`
- 저장 직전 중복 검증 수행

중복 오류 응답 예시:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "DUPLICATE_PERMISSION",
    "message": "동일 사용자에게 동일 권한이 이미 등록되어 있습니다.",
    "fieldErrors": [
      {
        "field": "permissionLevel",
        "rejectedValue": "ADMIN",
        "message": "동일 프로젝트/환경 범위에 같은 권한이 이미 존재합니다.",
        "code": "Duplicate"
      }
    ]
  }
}
```

### 선택형 사전 검증 API
- `GET /api/users/{userId}/permissions/check-duplicate?projectId=1&environmentId=10&permissionLevel=WRITE`

응답 예시:
```json
{
  "success": true,
  "data": {
    "duplicate": true,
    "message": "동일 권한이 이미 존재합니다."
  }
}
```

정책:
- 사전 검증 API는 UX 보조용
- 최종 차단은 저장 API가 담당

## 7.3 Help 페이지 데이터 제공 방식
- 기본 정책: 정적 서버 렌더링
- 구현 방식:
    - Thymeleaf 정적 템플릿
    - 별도 API 없이 페이지 제공

확장 가능안:
- FAQ나 운영 정책이 자주 바뀌면 CMS형 또는 Markdown 로더 방식으로 확장 가능

---

## 8. FE/BE 협업 전달 사항

## 8.1 버튼 노출 판단 공통 기준
- FE가 상태만 보고 버튼을 노출하지 않는다.
- 서버 응답의 `canApprove`, `canReject`, `actionBlockedReason`를 우선 사용한다.

## 8.2 중복 권한 UX 협업 포인트
- FE는 사전 안내
- BE는 최종 차단
- DB는 최종 무결성 보장

## 8.3 Help 페이지 협업 포인트
- PM이 문구/섹션 구조 제공
- FE는 섹션형 탐색 UI 제공
- BE는 정적 템플릿 전달 또는 최소 데이터 주입만 담당

---

## 9. 최종 정리
이번 업데이트로 다음을 명확히 한다.

1. `ReviewDetail`에서도 승인 권한 사용자는 `Approve / Reject` 가능 여부를 확인하고 처리할 수 있다.
2. 버튼 노출은 `Role + Resource + Status + Self Approval Rule`로 판단한다.
3. 권한 중복은 UI, API, DB 세 레벨에서 모두 방지한다.
4. `Help` 메뉴는 실제 사용자가 따라 할 수 있는 단계형 가이드로 제공한다.
5. FE/BE는 서버가 내려주는 액션 가능 플래그와 중복 검증 응답 구조를 공통 기준으로 사용한다.
