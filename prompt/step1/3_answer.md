# DB 마이그레이션 관리 서비스 화면 설계서

## 0. 설계 원칙

- 관리자형 B2B 서비스에 맞게 정보 밀도와 업무 효율을 우선한다.
- SPA 전환을 전제하지 않고 Thymeleaf SSR에 최적화한다.
- 핵심 흐름은 `요청 작성 -> 리뷰 -> 승인 -> migration 생성 -> 실행 추적` 이다.
- 버튼 노출과 실제 권한 검증은 분리한다. UI는 보조, 서버는 강제다.
- JavaScript는 다음 범위로 제한한다.
  - SQL textarea 높이 조절
  - 확인 모달
  - 필터 폼 보조
  - 경고/도움말 토글

---

## 1. 전체 화면 구조

## 1.1 네비게이션 구조

권장 구조는 `좌측 고정 사이드바 + 상단 유틸 바` 조합이다.

### 좌측 메뉴

- 대시보드
- 프로젝트
- 변경 요청
- 리뷰함
- 승인함
- Migration
- 실행 이력
- 관리자

### 상단 메뉴

- 현재 로그인 사용자명
- 현재 역할 요약
- 빠른 검색
- 알림 영역
- 로그아웃

### 채택 이유

- 메뉴 뎁스가 많고, 운영자가 반복적으로 여러 메뉴를 왕복한다.
- 상단만으로는 관리형 서비스에서 현재 위치 파악이 어렵다.
- 좌측 메뉴가 역할별 숨김 처리에 유리하다.

## 1.2 페이지 트리 구조

```text
로그인
└─ /login

대시보드
└─ /dashboard

프로젝트
├─ /projects
└─ /projects/{projectId}

변경 요청
├─ /change-requests
├─ /change-requests/new
├─ /change-requests/{id}
└─ /change-requests/{id}/edit

리뷰
├─ /reviews/pending
└─ /reviews/{changeRequestId}

승인
├─ /approvals/pending
└─ /approvals/{changeRequestId}

Migration
├─ /migrations
└─ /migrations/{id}

실행 이력
├─ /executions
└─ /executions/{migrationId}

관리자
├─ /admin/users
├─ /admin/users/{id}
├─ /admin/permissions
├─ /admin/projects
└─ /admin/environments
```

## 1.3 URL 구조 초안

| 영역 | URL 패턴 | 설명 |
|---|---|---|
| 인증 | `/login` | 로그인 |
| 대시보드 | `/dashboard` | 전체 현황 |
| 프로젝트 | `/projects`, `/projects/{projectId}` | 프로젝트 목록/상세 |
| 변경 요청 | `/change-requests/**` | 작성/조회/수정/제출 |
| 리뷰 | `/reviews/**` | 리뷰 대기/리뷰 처리 |
| 승인 | `/approvals/**` | 승인 대기/승인/반려 |
| Migration | `/migrations/**` | migration 이력 |
| 실행 | `/executions/**` | 적용 이력 |
| 관리자 | `/admin/**` | 사용자/권한/환경 관리 |

---

## 2. 화면 목록 정의

## 2.1 로그인 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 로그인 |
| URL | `/login` |
| 목적 | 사용자 인증 및 첫 진입 |
| 주요 컴포넌트 | 로그인 폼, 시스템 설명 패널, 오류 메시지 영역 |
| 표시 데이터 | 서비스명, 로그인 오류, 계정 잠금 안내 |
| 사용자 액션 | 아이디 입력, 비밀번호 입력, 로그인 |
| 역할별 노출 차이 | 없음 |

## 2.2 대시보드

| 항목 | 내용 |
|---|---|
| 화면명 | 대시보드 |
| URL | `/dashboard` |
| 목적 | 내 할 일과 전체 현황 요약 제공 |
| 주요 컴포넌트 | 상태 카드, 내 대기함, 최근 요청, 실패 이력 위젯 |
| 표시 데이터 | 요청 상태별 건수, 승인 대기 건수, 실패 건수, 최근 승인 건 |
| 사용자 액션 | 필터 이동, 상세 화면 이동 |
| 역할별 노출 차이 | Requester는 내 요청 중심, Reviewer/Approver는 대기함 강조, Admin은 전체 운영 통계 표시 |

## 2.3 프로젝트 목록 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 프로젝트 목록 |
| URL | `/projects` |
| 목적 | 접근 가능한 프로젝트 목록 조회 |
| 주요 컴포넌트 | 검색 바, 프로젝트 테이블, 상태 배지, 환경 수 컬럼 |
| 표시 데이터 | 프로젝트 코드, 이름, 상태, 환경 수, 내 권한 요약 |
| 사용자 액션 | 검색, 상세 진입 |
| 역할별 노출 차이 | 권한 없는 프로젝트는 기본 비노출, Admin은 전체 조회 |

## 2.4 프로젝트 상세 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 프로젝트 상세 |
| URL | `/projects/{projectId}` |
| 목적 | 프로젝트별 환경/권한/최근 요청 현황 파악 |
| 주요 컴포넌트 | 프로젝트 헤더, 환경 카드, 내 권한 표, 최근 요청 표 |
| 표시 데이터 | 프로젝트 정보, 환경 목록, 환경별 권한, 환경별 요청 건수 |
| 사용자 액션 | 환경별 요청 목록 이동, 요청 작성 이동 |
| 역할별 노출 차이 | Admin은 정책/환경 관리 링크 노출, 일반 사용자는 읽기 중심 |

## 2.5 변경 요청 목록 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 변경 요청 목록 |
| URL | `/change-requests` |
| 목적 | 요청 검색과 상태별 조회 |
| 주요 컴포넌트 | 필터 폼, 요청 테이블, 상태 배지, 페이지네이션 |
| 표시 데이터 | 요청번호, 제목, 프로젝트, 환경, 상태, 요청자, 수정일 |
| 사용자 액션 | 검색, 상태 필터, 정렬, 상세 이동, 신규 작성 |
| 역할별 노출 차이 | 신규 작성 버튼은 생성 권한 있을 때만 노출 |

## 2.6 변경 요청 등록 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 변경 요청 등록 |
| URL | `/change-requests/new` |
| 목적 | SQL 변경 요청 작성 및 임시저장/제출 |
| 주요 컴포넌트 | 기본 정보 폼, SQL 입력 영역, 정책 안내 박스, 검증 결과 박스, 액션 바 |
| 표시 데이터 | 프로젝트 목록, 환경 목록, 변경 유형, 정책 안내 |
| 사용자 액션 | 임시저장, 검증, 제출, 취소 |
| 역할별 노출 차이 | 권한 없는 프로젝트/환경은 선택 목록에서 제외 |

## 2.7 변경 요청 상세 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 변경 요청 상세 |
| URL | `/change-requests/{id}` |
| 목적 | 요청 본문, 상태, revision, 리뷰, migration 연결 이력 확인 |
| 주요 컴포넌트 | 상태 헤더, 메타 정보 패널, SQL 본문, revision 탭, 리뷰 타임라인, migration/실행 이력 패널 |
| 표시 데이터 | 요청 메타, SQL, 검증 결과, 리뷰 코멘트, migration 정보 |
| 사용자 액션 | 수정, 제출, 리뷰 이동, 승인 이동, 실행 이력 보기 |
| 역할별 노출 차이 | 요청자 본인에게만 수정 버튼, Reviewer/Approver에게 처리 버튼 노출 |

## 2.8 리뷰 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 리뷰 처리 |
| URL | `/reviews/{changeRequestId}` |
| 목적 | SQL 검토 및 보완 요청/리뷰 완료 처리 |
| 주요 컴포넌트 | 요청 요약 카드, SQL 비교 영역, 리뷰 코멘트 폼, 액션 버튼 그룹 |
| 표시 데이터 | 현재 revision SQL, 이전 revision diff 요약, 정책 경고 |
| 사용자 액션 | 리뷰 시작, 보완 요청, 리뷰 완료 |
| 역할별 노출 차이 | 리뷰 권한 사용자만 접근 가능 |

## 2.9 승인 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 승인 처리 |
| URL | `/approvals/{changeRequestId}` |
| 목적 | 최종 승인 또는 반려 |
| 주요 컴포넌트 | 승인 요약 패널, 자기 승인 경고, 승인 체크리스트, 승인/반려 폼 |
| 표시 데이터 | 요청자, 리뷰 이력, 검증 결과, 승인 가능 여부 |
| 사용자 액션 | 승인, 반려 |
| 역할별 노출 차이 | Approver/Admin만 접근, 자기 요청이면 승인 버튼 비활성화 |

## 2.10 Migration 목록 화면

| 항목 | 내용 |
|---|---|
| 화면명 | Migration 목록 |
| URL | `/migrations` |
| 목적 | 생성된 migration 이력 조회 |
| 주요 컴포넌트 | 검색/필터, 테이블, 상태 배지 |
| 표시 데이터 | version, fileName, 프로젝트, 환경, 생성일, linked request |
| 사용자 액션 | 상세 이동 |
| 역할별 노출 차이 | migration 조회 권한 있을 때만 메뉴/화면 노출 |

## 2.11 실행 이력 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 실행 이력 목록 |
| URL | `/executions` |
| 목적 | 적용 성공/실패/드리프트 조회 |
| 주요 컴포넌트 | 필터 바, 실행 이력 테이블, 오류 상세 expand row |
| 표시 데이터 | version, 환경, 실행 상태, 실행 일시, 실행자, 오류 메시지 |
| 사용자 액션 | 상세 보기, 오류 로그 펼치기 |
| 역할별 노출 차이 | Reviewer/Approver/Admin 중심 노출 |

## 2.12 관리자 권한 관리 화면

| 항목 | 내용 |
|---|---|
| 화면명 | 권한 관리 |
| URL | `/admin/permissions` |
| 목적 | 사용자별 프로젝트/환경 권한 부여/회수 |
| 주요 컴포넌트 | 사용자 검색 패널, 권한 매트릭스 테이블, 역할 토글, 저장 액션 바 |
| 표시 데이터 | 사용자 정보, 프로젝트/환경 목록, 역할/권한 현황 |
| 사용자 액션 | 사용자 선택, 권한 추가/회수, 저장 |
| 역할별 노출 차이 | Admin만 접근 |

---

## 3. 핵심 화면 상세 설계

## 3.1 로그인 화면

### 화면 목적

- 시스템 진입 시 인증을 수행한다.
- 로그인 실패, 계정 잠금, 세션 만료 상태를 명확히 안내한다.

### 레이아웃

```text
+------------------------------------------------------+
| 브랜드/서비스명                                      |
|------------------------------------------------------|
| 좌: 서비스 설명/보안 원칙 | 우: 로그인 카드          |
|                          | - 아이디                  |
|                          | - 비밀번호                |
|                          | - 오류 메시지             |
|                          | - 로그인 버튼             |
+------------------------------------------------------+
```

### 주요 컴포넌트

- 브랜드 블록
- 로그인 카드
- 오류 알림 박스
- 보안 안내 텍스트

### UX 포인트

- 로그인 실패 문구는 상단 고정 알림으로 표시
- 입력 오류는 필드 하단에 짧게 표시
- 운영형 서비스이므로 부가 링크 최소화

### 역할별 노출 차이

- 없음

## 3.2 프로젝트 목록 화면

### 화면 목적

- 사용자가 접근 가능한 프로젝트를 빠르게 찾고 상세로 진입한다.

### 레이아웃

```text
Header
Sidebar
Content
 ├─ 페이지 제목/브레드크럼
 ├─ 검색/필터 바
 ├─ 프로젝트 요약 수치
 └─ 프로젝트 테이블
```

### 테이블 컬럼

| 컬럼 | 설명 |
|---|---|
| 프로젝트 코드 | 예: BILLING |
| 프로젝트명 | 표시명 |
| 상태 | ACTIVE/INACTIVE |
| 환경 수 | 등록 환경 개수 |
| 내 권한 | CREATE / REVIEW / APPROVE 배지 |
| 최근 변경 요청 | 최근 요청일 |

### 사용자 액션

- 검색어 입력
- 상태 필터
- 프로젝트 상세 이동

### 역할별 차이

- Admin은 비활성 프로젝트도 조회 가능
- 일반 사용자는 권한 있는 프로젝트만 조회

## 3.3 프로젝트 상세 화면

### 화면 목적

- 프로젝트의 환경, 내 권한, 최근 변경 요청을 한 번에 확인한다.

### 레이아웃

```text
프로젝트 헤더
 ├─ 프로젝트명 / 코드 / 상태
 ├─ 설명
 └─ 우측 액션: 요청 작성

환경 요약 영역
 ├─ DEV 카드
 ├─ STG 카드
 └─ PRD 카드

하단 2단
 ├─ 좌: 내 권한 표
 └─ 우: 최근 변경 요청 표
```

### 환경 카드 구성

- 환경명
- 상태
- 내 역할 요약
- 정책 요약
- 요청 작성 버튼
- 해당 환경 요청 보기 링크

### 역할별 차이

- Admin은 환경 관리 링크 표시
- Approver는 승인 대기 건수 강조

## 3.4 변경 요청 등록 화면

### 화면 목적

- SQL 작성, 정책 확인, 임시저장, 제출을 한 화면에서 처리한다.

### 레이아웃

```text
상단: 페이지 제목 + 현재 선택 프로젝트/환경

좌 8칸
 ├─ 기본 정보 카드
 ├─ SQL 입력 카드
 ├─ 롤백/영향도 카드
 └─ 첨부 참조 카드

우 4칸
 ├─ 환경 정책 안내
 ├─ 권한 확인 정보
 ├─ SQL 검증 결과
 └─ 액션 바
```

### 주요 입력 필드

| 필드 | 형태 | 비고 |
|---|---|---|
| 프로젝트 | select | 권한 있는 프로젝트만 |
| 환경 | select | 선택 프로젝트 하위 권한 환경만 |
| 제목 | input | 필수 |
| 설명 | textarea | 필수 |
| 변경 유형 | radio/select | DDL, DML 등 |
| SQL 본문 | large textarea | 핵심 입력 |
| 영향 범위 | textarea | 선택 또는 필수 정책화 가능 |
| 롤백 계획 | textarea | 필수 권장 |
| 관련 티켓 | input | 선택 |

### SQL 입력 영역 설계

- 고정폭 폰트 사용
- 최소 높이 360px
- 줄번호는 MVP에서 비적용 가능, 대신 `white-space: pre` 보존
- 탭 크기 4 기준
- 스크롤 독립 영역
- 위험 SQL 경고는 입력 아래 경고 박스에 표시

### 액션 버튼

- `임시저장`
- `검증 후 제출`
- `취소`

### 역할별 차이

- 권한 없는 대상은 폼 진입 자체 차단
- 승인권한이 있어도 등록 권한이 없으면 작성 불가

## 3.5 변경 요청 상세 화면

### 화면 목적

- 요청의 현재 상태와 전체 이력을 한 화면에서 추적한다.

### 상단 헤더

- 요청번호
- 제목
- 상태 배지
- 프로젝트/환경
- 요청자
- 생성일/수정일

### 본문 레이아웃

```text
좌 8칸
 ├─ 요청 메타 정보
 ├─ SQL 본문
 ├─ 검증 결과
 ├─ revision 탭
 └─ 리뷰 타임라인

우 4칸
 ├─ 상태 요약 카드
 ├─ 가능 액션 카드
 ├─ migration 연결 카드
 └─ 실행 이력 요약 카드
```

### 주요 액션

- 수정
- 제출
- 리뷰하러 가기
- 승인하러 가기
- migration 상세 보기

### 역할별 차이

- Requester 본인:
  - `DRAFT`, `CHANGES_REQUESTED` 상태에서 수정/제출 가능
- Reviewer:
  - `REQUESTED`, `IN_REVIEW` 상태에서 리뷰 버튼 노출
- Approver:
  - `REVIEWED` 상태에서 승인 버튼 노출
  - 요청자 본인일 경우 비활성화 및 안내 문구 표시

## 3.6 리뷰/승인 화면

리뷰와 승인은 화면은 분리하되 구조는 유사하게 설계한다.

### 공통 레이아웃

```text
상단 요약 바
 ├─ 요청번호 / 제목 / 상태
 ├─ 요청자 / 프로젝트 / 환경
 └─ 최신 revision / 검증 상태

좌 7칸
 ├─ 현재 SQL
 ├─ revision 비교 요약
 └─ 기존 리뷰 타임라인

우 5칸
 ├─ 정책 체크리스트
 ├─ 권한/제약 안내
 └─ 처리 폼
```

### 리뷰 화면 처리 폼

- 리뷰 코멘트 textarea
- 액션:
  - `검토 시작`
  - `보완 요청`
  - `리뷰 완료`

### 승인 화면 처리 폼

- 승인 체크리스트
  - SQL 확인
  - 롤백 계획 확인
  - 자기 승인 아님 확인
- 승인 코멘트/반려 사유
- 액션:
  - `승인`
  - `반려`

### 자기 승인 금지 UI 처리

- 요청자와 현재 로그인 사용자가 같으면
  - 승인 버튼 disabled
  - 상단 경고 배너 표시
  - 문구: `요청자는 본인 요청을 승인할 수 없습니다. 다른 승인자에게 이관하십시오.`

## 3.7 관리자 권한 관리 화면

### 화면 목적

- 사용자의 프로젝트/환경별 권한을 매트릭스 형태로 관리한다.

### 레이아웃

```text
상단: 사용자 검색 + 필터

좌 3칸
 └─ 사용자 목록

우 9칸
 ├─ 사용자 기본 정보
 ├─ 프로젝트/환경 권한 매트릭스
 ├─ 역할 체크박스/토글
 └─ 저장/초기화 액션 바
```

### 권한 매트릭스 표 예시

| 프로젝트 | 환경 | Requester | Reviewer | Approver | Migration 조회 | 활성 |
|---|---|---|---|---|---|---|
| BILLING | DEV | 체크 | 체크 | - | 체크 | ON |
| BILLING | PRD | - | 체크 | 체크 | 체크 | ON |

### UX 포인트

- 사용자 선택 전 우측 패널 비활성화
- 변경사항이 있으면 저장 전 경고 표시
- 권한 충돌 시 상단 인라인 오류 표시

---

## 4. Thymeleaf 템플릿 구조 제안

## 4.1 layout 분리 방식

Thymeleaf Layout Dialect를 쓰지 않더라도 fragment 조합으로 충분하다.

권장 방식:

- 공통 레이아웃 템플릿 1개
- 영역별 fragment 분리
- 페이지별 본문 템플릿은 content 영역만 책임

## 4.2 fragment 분리 기준

| fragment | 역할 |
|---|---|
| `fragments/head` | meta, css, title |
| `fragments/header` | 상단 바 |
| `fragments/sidebar` | 좌측 메뉴 |
| `fragments/breadcrumb` | 브레드크럼 |
| `fragments/flash-message` | 성공/실패 메시지 |
| `fragments/form-errors` | 필드/전역 오류 |
| `fragments/status-badge` | 상태 배지 |
| `fragments/pagination` | 페이지네이션 |
| `fragments/modal` | 공통 확인 모달 |
| `fragments/sql-viewer` | SQL 출력 박스 |

## 4.3 header/sidebar/content/common modal 구조

```text
templates/
├─ layout/
│  └─ base.html
├─ fragments/
│  ├─ head.html
│  ├─ header.html
│  ├─ sidebar.html
│  ├─ breadcrumb.html
│  ├─ flash-message.html
│  ├─ form-errors.html
│  ├─ status-badge.html
│  ├─ pagination.html
│  ├─ modal.html
│  └─ sql-viewer.html
├─ auth/
├─ dashboard/
├─ projects/
├─ change/
├─ review/
├─ approval/
├─ migration/
├─ execution/
└─ admin/
```

`base.html` 예시 개념:

```html
<!DOCTYPE html>
<html lang="ko" xmlns:th="http://www.thymeleaf.org">
<head th:replace="~{fragments/head :: head(${pageTitle})}"></head>
<body class="app-shell">
  <aside th:replace="~{fragments/sidebar :: sidebar(${menu})}"></aside>
  <div class="app-main">
    <header th:replace="~{fragments/header :: header}"></header>
    <main class="app-content">
      <div th:replace="~{fragments/flash-message :: flashMessage}"></div>
      <section th:insert="${contentTemplate}"></section>
    </main>
  </div>
</body>
</html>
```

## 4.4 form validation 메시지 처리 방식

원칙:

- 필드 오류는 필드 하단
- 전역 오류는 폼 상단
- 상태 전이 오류는 페이지 상단 고정 알림

예시:

```html
<div class="form-field">
  <label for="title">제목</label>
  <input id="title" th:field="*{title}" class="input"/>
  <p class="field-error" th:if="${#fields.hasErrors('title')}" th:errors="*{title}"></p>
</div>
```

---

## 5. UX 정책

## 5.1 권한 없는 버튼/메뉴 처리 방식

정책:

1. 메뉴
   - 완전 권한 없음: 숨김
   - 읽기 권한만 있음: 조회 메뉴만 노출
2. 버튼
   - 행위 권한 없음: 비노출 우선
   - 업무 맥락상 이유 설명이 필요한 경우 disabled + 툴팁

예:

- 승인 버튼은 자기 승인 금지처럼 사용자가 이유를 알아야 하는 경우 disabled 처리
- 관리자 메뉴는 완전 비노출

## 5.2 승인 불가 상태 안내 방식

- 상세 화면 우측 액션 카드에 현재 상태 기반 안내 문구 표시
- 예:
  - `현재 상태에서는 승인할 수 없습니다. 리뷰 완료 후 승인 가능합니다.`
- 상태 배지 옆에 작은 헬프 문구 추가

## 5.3 자기 승인 금지 시 UI 처리 방식

- 승인 버튼 disabled
- 붉은색 경고 배너
- 리뷰 이력 아래에 정책 설명 문구 노출
- 반려는 정책상 허용 여부를 서버 규칙에 맞춰 노출

## 5.4 SQL 입력 영역의 가독성 개선 방안

- 고정폭 폰트: `Consolas`, `Menlo`, `monospace`
- 배경을 일반 폼보다 약간 짙게
- 줄 간격 1.5
- 탭/공백 유지
- SQL 정책 힌트와 금지 예시를 우측 패널에 고정
- read-only SQL 표시 시 코드 박스 스타일 사용

## 5.5 상태 뱃지 표시 규칙

- 모든 리스트와 상세 화면에 동일한 색 규칙 적용
- 색만 의존하지 않고 텍스트 동시 표시
- 아이콘은 최소화하고 상태명 가독성을 우선

---

## 6. 서버 렌더링 기준 폼 설계

## 6.1 GET/POST 흐름

### 생성 흐름

1. `GET /change-requests/new`
2. 사용자 입력
3. `POST /change-requests`
4. 성공 시 `redirect:/change-requests/{id}`
5. 실패 시 같은 템플릿 재렌더링

### 수정 흐름

1. `GET /change-requests/{id}/edit`
2. `POST /change-requests/{id}/edit`
3. 성공 시 상세로 리다이렉트

### 제출/승인/반려 흐름

- 모두 POST
- 성공 후 상세 화면으로 리다이렉트
- `RedirectAttributes`로 flash message 전달

## 6.2 에러 메시지 재표시

| 오류 유형 | 표시 위치 |
|---|---|
| 입력값 누락 | 필드 하단 |
| SQL 검증 실패 | SQL 입력 영역 아래 + 우측 검증 박스 |
| 권한 오류 | 페이지 상단 전역 경고 |
| 상태 전이 오류 | 상단 알림 + 액션 카드 설명 |

## 6.3 검색/필터/정렬

목록 화면 공통 설계:

- 검색 조건은 GET 파라미터 유지
- 예:
  - `?keyword=billing&status=REQUESTED&projectId=1&page=2&sort=createdAt,desc`
- 필터 폼은 상단 1줄 또는 2줄
- 필터 리셋 버튼 제공

## 6.4 페이지네이션

원칙:

- 서버 사이드 페이지네이션
- 정렬 상태와 필터 유지
- 리스트 하단 우측에 배치

표시 규칙:

- 이전/다음
- 페이지 번호 5개 단위 노출
- 총 건수와 현재 범위 표시

예:

`총 248건 중 21-40`

---

## 7. 화면 상태값 표현 규칙

| 상태 | 라벨 | 색상 규칙 | 화면 표현 |
|---|---|---|---|
| DRAFT | 작성중 | 회색 | 수정 가능, 제출 전 |
| REQUESTED | 요청됨 | 파랑 | 리뷰 대기 |
| IN_REVIEW | 검토중 | 남색 | Reviewer 처리 중 |
| CHANGES_REQUESTED | 보완요청 | 주황 | 요청자 재작업 필요 |
| REVIEWED | 리뷰완료 | 청록 | 승인 대기 |
| APPROVED | 승인됨 | 초록 | migration 생성 대기 또는 진행 |
| REJECTED | 반려됨 | 빨강 | 종료 상태 |
| GENERATED | 생성됨 | 보라 회색 | migration 생성 완료 |
| APPLIED | 적용완료 | 진초록 | 실행 성공 |
| FAILED | 적용실패 | 진빨강 | 오류 확인 필요 |
| CANCELLED | 취소됨 | 회색 | 사용자가 취소 |

### 상태별 상세 화면 문구 규칙

| 상태 | 보조 문구 |
|---|---|
| DRAFT | 아직 제출되지 않은 요청입니다. |
| REQUESTED | 리뷰어의 검토를 기다리고 있습니다. |
| IN_REVIEW | 현재 리뷰가 진행 중입니다. |
| CHANGES_REQUESTED | 리뷰 의견을 반영하여 다시 제출해야 합니다. |
| REVIEWED | 리뷰 완료되었습니다. 승인 대기 상태입니다. |
| APPROVED | 승인 완료되었습니다. migration 생성 대상입니다. |
| REJECTED | 반려된 요청입니다. 반려 사유를 확인하십시오. |
| GENERATED | Flyway migration 생성이 완료되었습니다. |
| APPLIED | 대상 환경에 적용이 확인되었습니다. |
| FAILED | 적용에 실패했습니다. 오류 로그를 확인하십시오. |

---

## 8. 산출물 형식

## 8.1 화면 설계서 구성

권장 목차:

1. 화면 구조도
2. 페이지 목록
3. 화면별 목적/권한/액션
4. 공통 컴포넌트 정의
5. 상태 및 메시지 규칙
6. 폼 흐름 및 예외 처리
7. 스타일 가이드

## 8.2 페이지별 컴포넌트 구조

### 로그인

- `login-card`
- `alert-banner`
- `brand-panel`

### 프로젝트 목록

- `page-header`
- `filter-toolbar`
- `summary-strip`
- `data-table`

### 변경 요청 상세

- `status-header`
- `meta-panel`
- `sql-viewer`
- `revision-tabs`
- `timeline-panel`
- `action-panel`

### 리뷰/승인

- `review-checklist`
- `sql-compare-panel`
- `comment-form`
- `decision-actions`

### 권한 관리

- `user-selector`
- `permission-matrix`
- `sticky-action-bar`

## 8.3 Thymeleaf template 디렉토리 구조 예시

```text
src/main/resources/templates
├─ layout
│  └─ base.html
├─ fragments
│  ├─ head.html
│  ├─ header.html
│  ├─ sidebar.html
│  ├─ breadcrumb.html
│  ├─ flash-message.html
│  ├─ form-errors.html
│  ├─ status-badge.html
│  ├─ pagination.html
│  ├─ sql-viewer.html
│  └─ confirm-modal.html
├─ auth
│  └─ login.html
├─ dashboard
│  └─ index.html
├─ projects
│  ├─ list.html
│  └─ detail.html
├─ change
│  ├─ list.html
│  ├─ form.html
│  ├─ detail.html
│  └─ edit.html
├─ review
│  ├─ pending.html
│  └─ detail.html
├─ approval
│  ├─ pending.html
│  └─ detail.html
├─ migration
│  ├─ list.html
│  └─ detail.html
├─ execution
│  ├─ list.html
│  └─ detail.html
└─ admin
   ├─ users.html
   ├─ permissions.html
   ├─ projects.html
   └─ environments.html
```

## 8.4 CSS 클래스 정책 또는 UI 스타일 가이드 초안

### 네이밍 원칙

- 기능 중심의 단순한 접두어 사용
- 예:
  - `app-*`
  - `page-*`
  - `panel-*`
  - `table-*`
  - `form-*`
  - `badge-*`
  - `state-*`

### 공통 클래스 예시

| 클래스 | 용도 |
|---|---|
| `app-shell` | 전체 레이아웃 |
| `app-sidebar` | 좌측 사이드바 |
| `app-header` | 상단 바 |
| `page-header` | 페이지 제목 영역 |
| `panel` | 카드형 박스 |
| `panel-title` | 카드 제목 |
| `data-table` | 표 공통 |
| `form-grid` | 폼 그리드 |
| `form-field` | 필드 래퍼 |
| `field-error` | 필드 오류 |
| `alert` | 공통 알림 |
| `badge` | 공통 배지 |
| `sql-box` | SQL 보기 영역 |

### 상태 배지 클래스 예시

| 클래스 | 상태 |
|---|---|
| `state-draft` | DRAFT |
| `state-requested` | REQUESTED |
| `state-in-review` | IN_REVIEW |
| `state-changes-requested` | CHANGES_REQUESTED |
| `state-reviewed` | REVIEWED |
| `state-approved` | APPROVED |
| `state-rejected` | REJECTED |
| `state-generated` | GENERATED |
| `state-applied` | APPLIED |
| `state-failed` | FAILED |

### 스타일 방향

- 배경은 밝은 중성 계열
- 카드와 표의 구분선을 명확히 둔다
- 강조색은 파랑/초록/빨강 위주로 제한한다
- 불필요한 애니메이션은 배제한다
- 폰트는 시스템 기본 또는 가독성 높은 산세리프를 사용한다

---

## 9. 구현 우선순위 제안

## 9.1 MVP 우선 화면

1. 로그인
2. 대시보드
3. 프로젝트 목록/상세
4. 변경 요청 목록/등록/상세
5. 리뷰 화면
6. 승인 화면
7. Migration 목록/상세
8. 실행 이력 목록
9. 관리자 권한 관리

## 9.2 후순위 화면

1. 통계 고도화 대시보드
2. 알림함
3. SQL diff 전용 뷰어
4. 감사 로그 전용 고급 검색 화면

---

## 10. 구현 시 주의사항

1. Thymeleaf에서 권한별 분기만 믿지 말고 서버에서 동일 검증을 반복해야 한다.
2. 목록 화면의 필터 상태는 항상 URL query string에 유지해야 운영자가 링크를 공유하기 쉽다.
3. SQL 본문은 HTML escape 처리 후 출력해야 한다.
4. 승인/반려/제출 버튼은 모두 POST + CSRF 보호를 적용해야 한다.
5. 상태 배지와 액션 가능 여부는 공통 fragment 또는 helper로 일관되게 관리해야 한다.
