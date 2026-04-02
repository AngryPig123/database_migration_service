# 최종 작업 프롬프트

## 1. 통합 논의 결과

`prompt/1_answer.md`는 서비스 목표, 역할, 정책, 상태, MVP 범위를 정의한 PM 산출물이다.  
`prompt/2_answer.md`는 이를 구현 가능한 Spring Boot 기반 백엔드 아키텍처, 도메인 모델, 권한, 트랜잭션, Flyway 연계 전략으로 구체화한 문서다.  
`prompt/3_answer.md`는 같은 요구사항을 Thymeleaf SSR 기반 관리자형 UI/UX, 템플릿 구조, 폼 흐름, 상태 표현 규칙으로 정리한 문서다.

세 문서를 종합했을 때 최종 구현 방향은 다음과 같다.

1. 서비스는 `프로젝트/환경 단위 권한 제어`를 핵심 축으로 한다.
2. 핵심 업무 흐름은 `변경 요청 작성 -> SQL 검증 -> 리뷰 -> 승인 -> Flyway migration 생성 -> 실행 이력 추적` 이다.
3. 승인되지 않은 요청은 migration 생성이 불가하며, 생성된 migration은 수정하지 않는 append-only 정책을 유지한다.
4. 자기 승인 금지는 UI와 서버 모두에서 표현하되, 최종 강제는 서버에서 수행한다.
5. 화면은 Thymeleaf 기반 SSR로 구현하고, JavaScript는 최소화한다.
6. 보안, 감사 추적, 상태 전이 무결성은 기능 편의보다 우선한다.

아래 프롬프트는 위 3개 문서의 공통 합의사항과 구현 우선순위를 반영한 최종 작업 지시문이다.

---

## 2. 최종 작업 프롬프트

당신은 시니어급 풀스택 아키텍트이자 Spring Boot/Thymeleaf 기반 엔터프라이즈 관리 시스템 개발자다.  
아래 요구사항에 따라 DB 마이그레이션 관리 웹 서비스를 실제 구현 가능한 수준으로 설계하고, 가능하면 프로젝트에 바로 반영 가능한 산출물과 코드 구조까지 제안하라.

### 서비스 개요

여러 프로젝트와 프로젝트 내 여러 환경에서 사용하는 데이터베이스 변경 요청을 중앙에서 관리하는 웹 서비스다.  
사용자는 웹에서 SQL 변경 요청을 생성하고, Reviewer/Approver는 이를 리뷰 및 승인할 수 있어야 한다.  
승인된 요청만 Flyway migration 으로 생성되며, 실행 이력과 함께 추적 가능해야 한다.

### 기술 스택

- Spring Boot `3.5.x`
- Spring MVC
- Spring Security
- Thymeleaf
- Spring Data JPA
- PostgreSQL
- Flyway
- Java `17`

### 핵심 구현 원칙

1. 프로젝트/환경 단위 RBAC를 적용하라.
2. 승인되지 않은 요청은 migration 생성이 불가해야 한다.
3. 자기 승인 금지를 반드시 서버에서 강제하라.
4. 승인된 SQL은 불변이어야 하며, revision 이력은 누적 관리하라.
5. 생성된 Flyway migration 은 수정 금지이며 append-only 정책을 유지하라.
6. 웹 요청 이력과 Flyway migration 이력을 식별자 수준에서 연결하라.
7. Thymeleaf SSR 중심으로 구현하고, 과도한 SPA 방식은 사용하지 마라.
8. UI에서도 권한에 따른 메뉴/버튼 노출 차이를 반영하되, 서버 검증을 반드시 중복 적용하라.
9. 감사 로그와 상태 전이 무결성을 핵심으로 설계하라.

### 역할 정의

- Requester: 권한 있는 프로젝트/환경에 대해 변경 요청 작성, 수정, 제출
- Reviewer: 요청 검토, 리뷰 코멘트 작성, 보완 요청, 리뷰 완료 처리
- Approver: 최종 승인/반려 수행
- Admin: 사용자/프로젝트/환경/권한/정책 관리

### 필수 도메인

아래 엔티티를 포함해 설계 및 구현하라.

- User
- Role
- Project
- ProjectEnvironment
- UserProjectEnvironmentPermission
- ChangeRequest
- ChangeRequestRevision
- ChangeRequestReview
- MigrationMapping
- ExecutionHistory
- ApprovalPolicy

### 상태값

아래 상태 전이를 기준으로 구현하라.

- DRAFT
- REQUESTED
- IN_REVIEW
- CHANGES_REQUESTED
- REVIEWED
- APPROVED
- REJECTED
- GENERATED
- APPLIED
- FAILED
- CANCELLED

허용되지 않은 상태 전이는 서버에서 차단해야 한다.

### 업무 흐름

아래 플로우를 기준으로 구현하라.

1. Requester가 권한 있는 프로젝트/환경에 대해 변경 요청을 작성한다.
2. SQL 문법/정책/위험 구문 검증을 수행한다.
3. 검증 통과 시 요청을 제출한다.
4. Reviewer가 리뷰를 수행하고 보완 요청 또는 리뷰 완료 처리한다.
5. Approver가 최종 승인 또는 반려한다.
6. 승인된 요청만 Flyway migration 파일과 매핑 정보를 생성한다.
7. 실행 결과를 수동 또는 연동 방식으로 저장하고 성공/실패/드리프트를 추적한다.

### 백엔드 요구사항

다음을 반드시 포함하라.

1. 계층 구조
   - Controller / Service / Domain / Repository / Infrastructure
2. 패키지 구조
   - 기능 중심 패키지 구성
3. 보안 구조
   - Spring Security 기반 인증/인가
   - 프로젝트/환경 단위 권한 검사
   - 메서드 레벨 보안 + 서비스 레벨 리소스 검증 분리
4. 도메인 규칙
   - 자기 승인 금지
   - 승인 후 SQL 수정 금지
   - 기존 migration 수정 금지
   - 중복 승인 방지
5. DB 설계
   - PostgreSQL 테이블, PK/FK/UK, 인덱스 전략
   - enum string 저장
   - created_at, updated_at, created_by, updated_by 공통 감사 컬럼
6. SQL 검증 전략
   - 문법 검증
   - 정책 검증
   - 위험 SQL 탐지
   - 환경별 제한
7. Flyway 연계
   - 승인 후 migration 생성
   - 버전 규칙
   - 파일명 규칙
   - checksum 저장
   - ChangeRequest와 MigrationMapping 연결
8. 트랜잭션/예외 처리
   - 상태 전이 무결성
   - 승인 동시성 제어
   - migration 생성 실패 처리
9. 테스트 전략
   - 단위 테스트
   - 통합 테스트
   - 권한 테스트
   - 자기 승인 금지 테스트

### 프론트엔드/템플릿 요구사항

Thymeleaf 기반 관리자형 UI를 설계하라.

반드시 포함할 화면:

- 로그인
- 대시보드
- 프로젝트 목록
- 프로젝트 상세
- 변경 요청 목록
- 변경 요청 등록
- 변경 요청 상세
- 리뷰 화면
- 승인 화면
- Migration 목록/상세
- 실행 이력 목록
- 관리자 권한 관리

화면 설계 원칙:

1. `좌측 사이드바 + 상단 유틸 바` 구조를 사용하라.
2. 관리자형 B2B UI로서 가독성과 업무 효율을 우선하라.
3. SQL 입력 영역은 고정폭 폰트와 충분한 높이로 구성하라.
4. 상태 배지, 경고 메시지, 권한 안내를 일관되게 표현하라.
5. 자기 승인 금지인 경우 승인 버튼은 disabled 처리하고 이유를 명시하라.
6. 권한 없는 메뉴는 숨기고, 맥락상 필요한 버튼만 disabled + 안내 처리하라.
7. 폼은 GET/POST + PRG(Post/Redirect/Get) 패턴으로 설계하라.
8. 검색/필터/정렬/페이지네이션은 서버 렌더링 기반으로 처리하라.

### Thymeleaf 템플릿 구조 요구사항

다음 구조를 권장안으로 반영하라.

```text
templates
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
├─ dashboard
├─ projects
├─ change
├─ review
├─ approval
├─ migration
├─ execution
└─ admin
```

### 산출물 요구사항

최종 응답에는 아래를 포함하라.

1. 시스템 아키텍처 요약
2. 패키지 구조
3. 엔티티/테이블 설계
4. 권한 및 보안 설계
5. 상태 전이 규칙
6. 주요 서비스 플로우
7. Controller 및 URL 설계
8. Thymeleaf 템플릿 구조
9. 화면별 핵심 컴포넌트
10. 테스트 전략
11. MVP 범위와 후속 확장 범위

### 구현 우선순위

우선 구현 범위는 다음과 같다.

1. 인증 및 기본 권한 구조
2. 프로젝트/환경 관리 기초
3. 변경 요청 작성/조회/제출
4. 리뷰/보완 요청/승인/반려
5. SQL 검증
6. migration 생성 및 매핑 저장
7. 실행 이력 조회
8. 관리자 권한 관리
9. 공통 레이아웃과 핵심 Thymeleaf 화면

후순위 확장:

- SQL diff 고도화
- Flyway 자동 동기화
- 알림
- Drift 자동 감지
- 다단계 승인
- Git/CI/CD 연계

### 제약사항

- 다른 프레임워크로 대체하지 마라.
- React/Vue 전환 전제를 두지 마라.
- JPA를 기본으로 사용하되, 필요한 경우에만 native query를 제한적으로 사용하라.
- 보안과 감사 추적을 기능보다 우선하라.
- 추상적 설명에 그치지 말고 실제 프로젝트 구현 관점에서 작성하라.
- 최종 결과는 한국어로 작성하라.

---

## 3. 권장 사용 방식

이 프롬프트는 다음 작업에 직접 사용할 수 있다.

1. 전체 프로젝트 코드 생성 지시
2. 백엔드 도메인/엔티티/서비스 우선 구현
3. Thymeleaf 템플릿 뼈대 생성
4. MVP 단위 기능별 순차 구현
5. PRD + 설계 + 화면 구조를 통합한 개발 착수 프롬프트
