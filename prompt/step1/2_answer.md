# DB 마이그레이션 관리 서비스 아키텍처 설계서

## 0. 전제

- 기준 기술 스택: Spring Boot `3.5.13`, Spring Security, Thymeleaf, PostgreSQL, Flyway, Spring Data JPA
- Java 버전: `17`
- 렌더링 방식: 서버 사이드 렌더링(SSR) 중심, Thymeleaf 사용
- 아키텍처 원칙:
  - 보안과 감사 추적을 최우선으로 둔다.
  - 승인된 SQL만 migration으로 생성한다.
  - 기존 migration은 수정하지 않는다.
  - 상태 전이와 권한 검증은 서버에서 강제한다.
  - 프로젝트/환경 단위 권한을 UI와 서비스 모두에서 이중 검증한다.

---

## 1. 아키텍처 제안

### 1.1 계층 구조

본 서비스는 전형적인 Spring MVC + Domain Service + Repository 구조를 채택한다.

1. Presentation Layer
   - Thymeleaf View
   - MVC Controller
   - Form DTO / ViewModel
2. Application Layer
   - Use case 중심 Service
   - 트랜잭션 경계 관리
   - 상태 전이 오케스트레이션
3. Domain Layer
   - Entity
   - Enum
   - Domain Policy
   - Validator
4. Infrastructure Layer
   - JPA Repository
   - Security 구현체
   - Flyway 연계 컴포넌트
   - SQL 파서/검증기
   - 파일 생성기
   - 감사 로그 저장소

### 1.2 MVC 기준 구성

| 계층 | 구성 요소 | 역할 |
|---|---|---|
| Controller | `ChangeRequestController`, `ReviewController`, `MigrationController` | 요청 수신, 폼 바인딩, 화면 분기 |
| Service | `ChangeRequestService`, `ReviewService`, `ApprovalService` | 유스케이스 처리, 트랜잭션, 정책 집행 |
| Domain | `ChangeRequest`, `ApprovalPolicy`, `ExecutionHistory` | 핵심 상태와 비즈니스 규칙 보유 |
| Repository | JPA Repository 인터페이스 | 영속화 및 조회 |
| View | Thymeleaf template | 목록/상세/폼 렌더링 |

### 1.3 패키지 구조

`com.dms` 기준 권장 패키지 구조는 다음과 같다.

```text
com.dms
├─ common
│  ├─ audit
│  ├─ config
│  ├─ error
│  ├─ jpa
│  ├─ security
│  ├─ time
│  └─ web
├─ domain
│  ├─ user
│  │  ├─ entity
│  │  ├─ repository
│  │  └─ service
│  ├─ project
│  │  ├─ entity
│  │  ├─ repository
│  │  └─ service
│  ├─ permission
│  │  ├─ entity
│  │  ├─ repository
│  │  └─ service
│  ├─ change
│  │  ├─ entity
│  │  ├─ repository
│  │  ├─ service
│  │  ├─ policy
│  │  └─ validator
│  ├─ review
│  │  ├─ entity
│  │  ├─ repository
│  │  └─ service
│  ├─ migration
│  │  ├─ entity
│  │  ├─ repository
│  │  ├─ service
│  │  └─ flyway
│  └─ execution
│     ├─ entity
│     ├─ repository
│     └─ service
├─ interfaceweb
│  ├─ auth
│  ├─ dashboard
│  ├─ change
│  ├─ review
│  ├─ migration
│  ├─ admin
│  └─ audit
└─ support
   ├─ sql
   ├─ checksum
   └─ slug
```

### 1.4 서비스/도메인/리포지토리 역할

| 구분 | 역할 | 설계 원칙 |
|---|---|---|
| Service | 유스케이스 단위 오케스트레이션 | 트랜잭션 경계는 Service에 둔다 |
| Domain Entity | 상태와 핵심 불변성 표현 | 상태 전이 로직을 엔티티 메서드에 일부 포함 |
| Domain Policy | 자기 승인 금지, 상태 전이 검증, append-only 규칙 | 서비스에서 호출하되 엔티티와 분리 |
| Repository | Aggregate 저장/조회 | 복잡한 검색은 QueryDSL 또는 native query 허용 |

### 1.5 Thymeleaf 연계 방식

1. Controller는 화면 단위 ViewModel을 만든다.
2. Form 제출은 POST-Redirect-GET 패턴을 사용한다.
3. 권한별 버튼 노출은 `sec:authorize`와 서버 검증을 함께 사용한다.
4. SQL 검증 오류, 상태 전이 오류, 권한 오류는 `BindingResult` 또는 전역 예외 처리로 출력한다.
5. 목록 페이지는 검색 조건 DTO와 Page 객체를 함께 모델에 담는다.

예시:

```java
@GetMapping("/change-requests/{id}")
public String detail(@PathVariable Long id, Model model, @AuthenticationPrincipal AuthUser principal) {
    ChangeRequestDetailView view = changeRequestQueryService.getDetail(id, principal.userId());
    model.addAttribute("view", view);
    return "change/detail";
}
```

---

## 2. 도메인 모델 설계

## 2.1 User

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| username | String | 로그인 ID, UK |
| passwordHash | String | 암호화 비밀번호 |
| displayName | String | 사용자 표시명 |
| email | String | 이메일 |
| status | UserStatus | ACTIVE, INACTIVE, LOCKED |
| lastLoginAt | Instant | 마지막 로그인 시각 |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |
| updatedAt | Instant | 수정 시각 |
| updatedBy | String | 수정자 |

### 관계

- `User 1:N UserProjectEnvironmentPermission`
- `User 1:N ChangeRequest` as requester
- `User 1:N ChangeRequestReview`
- `User 1:N ExecutionHistory`

### 책임

- 인증 대상 사용자 식별
- 계정 활성/잠금 상태 관리

### 제약 조건

- `username` 유니크
- `status != ACTIVE` 인 경우 로그인 제한

## 2.2 Role

역할은 고정 코드 테이블 또는 enum 기반 운영이 적합하다. MVP에서는 enum + 참조 테이블 혼합 구성을 권장한다.

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| code | String | REQUESTER, REVIEWER, APPROVER, ADMIN |
| name | String | 역할명 |
| description | String | 설명 |

### 관계

- `Role 1:N UserProjectEnvironmentPermission`

### 책임

- 프로젝트/환경별 부여 가능한 역할 정의

### 제약 조건

- `code` 유니크

## 2.3 Project

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| code | String | 프로젝트 식별 코드, UK |
| name | String | 프로젝트명 |
| description | String | 설명 |
| status | ProjectStatus | ACTIVE, INACTIVE |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |
| updatedAt | Instant | 수정 시각 |
| updatedBy | String | 수정자 |

### 관계

- `Project 1:N ProjectEnvironment`
- `Project 1:N ChangeRequest`
- `Project 1:N ApprovalPolicy`

### 책임

- 변경 요청의 상위 경계 제공

### 제약 조건

- `code` 유니크
- 비활성 프로젝트에는 신규 요청 생성 불가

## 2.4 ProjectEnvironment

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| projectId | Long | FK |
| code | String | DEV, STG, PRD 등 |
| name | String | 환경명 |
| dbIdentifier | String | 외부 DB 식별자 |
| sequenceNo | Integer | 환경 정렬 순서 |
| status | EnvironmentStatus | ACTIVE, INACTIVE |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |
| updatedAt | Instant | 수정 시각 |
| updatedBy | String | 수정자 |

### 관계

- `ProjectEnvironment N:1 Project`
- `ProjectEnvironment 1:N UserProjectEnvironmentPermission`
- `ProjectEnvironment 1:N ChangeRequest`
- `ProjectEnvironment 1:N MigrationMapping`
- `ProjectEnvironment 1:N ExecutionHistory`
- `ProjectEnvironment 1:1 ApprovalPolicy` 또는 `1:N` 이력형 정책

### 책임

- 권한과 정책이 적용되는 실제 타깃 환경 정의

### 제약 조건

- `(project_id, code)` 유니크
- 비활성 환경에는 신규 요청/승인 불가

## 2.5 UserProjectEnvironmentPermission

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| userId | Long | FK |
| projectId | Long | FK |
| environmentId | Long | FK |
| roleId | Long | FK |
| canCreate | boolean | 요청 생성 |
| canSubmit | boolean | 요청 제출 |
| canReview | boolean | 리뷰 |
| canApprove | boolean | 승인 |
| canViewMigration | boolean | migration 조회 |
| active | boolean | 권한 활성 여부 |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |
| updatedAt | Instant | 수정 시각 |
| updatedBy | String | 수정자 |

### 관계

- `N:1 User`
- `N:1 Project`
- `N:1 ProjectEnvironment`
- `N:1 Role`

### 책임

- 사용자별 프로젝트/환경 단위 권한 정의

### 제약 조건

- `(user_id, environment_id, role_id)` 유니크
- 환경과 프로젝트 FK가 논리적으로 일치해야 함

## 2.6 ChangeRequest

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| requestNo | String | 업무용 식별자, UK |
| projectId | Long | FK |
| environmentId | Long | FK |
| requesterId | Long | FK |
| title | String | 제목 |
| description | String | 설명 |
| changeType | ChangeType | DDL, DML, REFERENCE_DATA, HOTFIX |
| status | ChangeRequestStatus | 상태 |
| currentSql | Text | 최신 SQL 스냅샷 |
| currentSqlHash | String | 최신 SQL 해시 |
| rollbackPlan | Text | 롤백 계획 |
| impactSummary | Text | 영향 범위 |
| ticketRef | String | 외부 티켓 번호 |
| requestedAt | Instant | 제출 시각 |
| reviewedAt | Instant | 리뷰 완료 시각 |
| approvedAt | Instant | 승인 시각 |
| rejectedAt | Instant | 반려 시각 |
| version | Long | 낙관적 락 버전 |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |
| updatedAt | Instant | 수정 시각 |
| updatedBy | String | 수정자 |

### 관계

- `N:1 Project`
- `N:1 ProjectEnvironment`
- `N:1 User(requester)`
- `1:N ChangeRequestRevision`
- `1:N ChangeRequestReview`
- `1:1 MigrationMapping` 또는 `1:N` 확장 가능

### 책임

- 변경 요청의 현재 상태와 최신 SQL 보유
- 상태 전이 관리
- 승인 이후 불변성 기준점 제공

### 제약 조건

- `requestNo` 유니크
- `APPROVED` 이후 `currentSql`, `currentSqlHash` 수정 금지
- `GENERATED` 이후 재승인 불가

## 2.7 ChangeRequestRevision

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| changeRequestId | Long | FK |
| revisionNo | Integer | 1부터 증가 |
| sqlContent | Text | 해당 revision SQL |
| sqlHash | String | SQL hash |
| changeSummary | String | 수정 요약 |
| validationResult | Jsonb | 검증 결과 snapshot |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |

### 관계

- `N:1 ChangeRequest`

### 책임

- SQL 변경 이력 보존
- 승인 시점 SQL과 제출 시점 SQL 비교 근거 제공

### 제약 조건

- `(change_request_id, revision_no)` 유니크
- 삭제 금지

## 2.8 ChangeRequestReview

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| changeRequestId | Long | FK |
| reviewerId | Long | FK |
| reviewType | ReviewType | REVIEW, CHANGES_REQUESTED, APPROVAL, REJECTION |
| comment | Text | 코멘트 |
| reviewedRevisionNo | Integer | 검토 대상 revision |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |

### 관계

- `N:1 ChangeRequest`
- `N:1 User(reviewer)`

### 책임

- 리뷰 및 승인/반려 활동 이력 저장

### 제약 조건

- 코멘트 없는 `CHANGES_REQUESTED`, `REJECTION` 금지

## 2.9 MigrationMapping

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| changeRequestId | Long | FK |
| projectId | Long | FK |
| environmentId | Long | FK |
| flywayVersion | String | 예: `20260402.0001` |
| flywayDescription | String | 설명 slug |
| fileName | String | 실제 파일명 |
| filePath | String | 저장 경로 또는 저장소 키 |
| sqlHash | String | 승인 SQL hash |
| fileChecksum | String | 생성 파일 checksum |
| generatedStatus | MigrationGeneratedStatus | GENERATED, FAILED |
| generatedAt | Instant | 생성 시각 |
| generatedBy | String | 생성 주체 |
| immutableFlag | boolean | 수정 금지 플래그 |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |

### 관계

- `1:1 ChangeRequest`
- `N:1 Project`
- `N:1 ProjectEnvironment`
- `1:N ExecutionHistory`

### 책임

- 승인된 요청과 Flyway migration 메타데이터 연결

### 제약 조건

- `change_request_id` 유니크
- `flyway_version` 유니크 범위는 환경별 또는 전체 정책에 따라 결정
- `immutable_flag = true` 이후 수정 금지

## 2.10 ExecutionHistory

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| migrationMappingId | Long | FK |
| environmentId | Long | FK |
| executionStatus | ExecutionStatus | PENDING, APPLIED, FAILED, DRIFTED |
| executionType | ExecutionType | MANUAL, SYNC, BATCH |
| flywayInstalledRank | Integer | schema history installed_rank |
| flywayVersion | String | 참조 버전 |
| flywayDescription | String | 참조 설명 |
| executedBy | String | 실행자 또는 수집 주체 |
| executedAt | Instant | 실행 시각 |
| success | boolean | 성공 여부 |
| errorCode | String | 에러 코드 |
| errorMessage | Text | 에러 메시지 |
| rawLog | Text | 원본 로그 일부 |
| driftDetected | boolean | drift 여부 |
| driftSummary | Text | drift 상세 |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |

### 관계

- `N:1 MigrationMapping`
- `N:1 ProjectEnvironment`

### 책임

- 각 환경별 적용 결과 추적
- 실패/오류/드리프트 기록

### 제약 조건

- 동일 migration에 대해 다수 실행 이력 허용
- 성공 이력 이후 실패 이력도 별도 기록 가능

## 2.11 ApprovalPolicy

### 필드

| 필드 | 타입 | 설명 |
|---|---|---|
| id | Long | PK |
| projectId | Long | FK, nullable |
| environmentId | Long | FK |
| minReviewerCount | Integer | 최소 리뷰 수 |
| approverRequired | boolean | 승인 필요 여부 |
| prohibitSelfApproval | boolean | 자기 승인 금지 |
| allowDml | boolean | DML 허용 여부 |
| allowMultiStatement | boolean | 다중 statement 허용 여부 |
| forbiddenPatterns | Jsonb | 금지 패턴 목록 |
| active | boolean | 활성 여부 |
| effectiveFrom | Instant | 적용 시작 |
| effectiveTo | Instant | 적용 종료 |
| createdAt | Instant | 생성 시각 |
| createdBy | String | 생성자 |
| updatedAt | Instant | 수정 시각 |
| updatedBy | String | 수정자 |

### 관계

- `N:1 Project`
- `N:1 ProjectEnvironment`

### 책임

- 환경별 SQL/승인 정책 정의

### 제약 조건

- 활성 정책은 동일 환경 기준 기간 중복 금지

---

## 3. 데이터베이스 설계

## 3.1 PostgreSQL 테이블 설계안

### 핵심 테이블 목록

1. `users`
2. `roles`
3. `projects`
4. `project_environments`
5. `user_project_env_permissions`
6. `change_requests`
7. `change_request_revisions`
8. `change_request_reviews`
9. `migration_mappings`
10. `execution_histories`
11. `approval_policies`
12. `audit_logs`

### 예시 DDL 설계 원칙

- PK는 `bigint generated by default as identity`
- 상태값은 PostgreSQL `varchar` 저장
- 정책 결과/검증 결과는 `jsonb`
- 긴 SQL과 로그는 `text`
- 감사 컬럼은 모든 업무 테이블 공통 적용

### PK/FK/UK 요약

| 테이블 | PK | 주요 UK | 주요 FK |
|---|---|---|---|
| users | id | username | - |
| roles | id | code | - |
| projects | id | code | - |
| project_environments | id | `(project_id, code)` | `project_id -> projects.id` |
| user_project_env_permissions | id | `(user_id, environment_id, role_id)` | user/project/environment/role |
| change_requests | id | request_no | project/environment/requester |
| change_request_revisions | id | `(change_request_id, revision_no)` | `change_request_id` |
| change_request_reviews | id | - | `change_request_id`, `reviewer_id` |
| migration_mappings | id | `change_request_id`, `file_name` | change/project/environment |
| execution_histories | id | - | `migration_mapping_id`, `environment_id` |
| approval_policies | id | - | `project_id`, `environment_id` |

## 3.2 인덱스 전략

| 테이블 | 인덱스 | 목적 |
|---|---|---|
| `change_requests` | `(project_id, environment_id, status)` | 목록 조회 |
| `change_requests` | `(requester_id, status, created_at desc)` | 내 요청 조회 |
| `change_requests` | `(approved_at desc)` | 승인 이력 조회 |
| `change_request_revisions` | `(change_request_id, revision_no desc)` | 최신 revision 조회 |
| `change_request_reviews` | `(change_request_id, created_at desc)` | 리뷰 이력 조회 |
| `migration_mappings` | `(environment_id, generated_at desc)` | 환경별 migration 조회 |
| `migration_mappings` | `(flyway_version)` | version lookup |
| `execution_histories` | `(migration_mapping_id, executed_at desc)` | 실행 이력 조회 |
| `execution_histories` | `(environment_id, execution_status, executed_at desc)` | 실패/성공 목록 조회 |
| `user_project_env_permissions` | `(user_id, environment_id, active)` | 인가 체크 |

## 3.3 상태값 저장 방식

- JPA enum은 `@Enumerated(EnumType.STRING)` 사용
- DB에는 사람이 읽을 수 있는 문자열 저장
- 상태 추가 시 migration 필요
- 상태 전이 규칙은 DB 제약보다 애플리케이션 서비스에서 강제

권장 enum:

```java
public enum ChangeRequestStatus {
    DRAFT, REQUESTED, IN_REVIEW, CHANGES_REQUESTED, REVIEWED,
    APPROVED, REJECTED, GENERATED, APPLIED, FAILED, CANCELLED
}
```

## 3.4 감사 컬럼 전략

모든 업무 테이블에 다음 공통 컬럼을 둔다.

| 컬럼 | 설명 |
|---|---|
| created_at | 생성 시각 |
| created_by | 생성자 username 또는 system |
| updated_at | 수정 시각 |
| updated_by | 수정자 username 또는 system |

JPA Auditing 적용:

- `@EnableJpaAuditing`
- `AuditorAware<String>` 구현
- `BaseAuditEntity` 추상 클래스로 공통화

추가로 승인/리뷰/실행 같은 이벤트성 로그는 별도 이력 테이블에 저장한다. 단순 `updated_at`만으로는 감사 추적 요건을 충족하지 못한다.

---

## 4. 권한 설계

## 4.1 Spring Security 기반 인증/인가 구조

### 인증

- 폼 로그인 기반
- `UserDetailsService`로 `users` 조회
- `PasswordEncoder`는 BCrypt 사용
- 성공 시 사용자 기본 정보와 권한 캐시를 `AuthUserPrincipal`에 적재

### 인가

1. URL 레벨 기본 보호
2. 메서드 레벨 사전 필터
3. 서비스 레벨 대상 리소스 검증

### 권장 구성

```java
http
  .authorizeHttpRequests(auth -> auth
      .requestMatchers("/login", "/css/**", "/js/**").permitAll()
      .requestMatchers("/admin/**").hasRole("ADMIN")
      .anyRequest().authenticated()
  )
  .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/dashboard", true));
```

## 4.2 프로젝트/환경 단위 권한 체크 방식

권한은 단순 Role 기반이 아니라 `대상 환경 + 액션` 조합으로 확인해야 한다.

권장 방식:

1. `PermissionChecker` 컴포넌트 제공
2. 내부적으로 `user_project_env_permissions` 조회
3. 조회 결과 없거나 inactive면 거부
4. 프로젝트와 환경 관계도 검증

예시 메서드:

```java
boolean hasCreatePermission(Long userId, Long environmentId);
boolean hasReviewPermission(Long userId, Long environmentId);
boolean hasApprovePermission(Long userId, Long environmentId);
```

## 4.3 메서드 레벨 보안과 서비스 레벨 검증 분리

| 레이어 | 책임 |
|---|---|
| Controller / `@PreAuthorize` | 대략적 접근 제한 |
| Service | 실제 대상 리소스 권한 검증 |
| Domain Policy | 자기 승인 금지, 상태 전이 제한 |

예시:

```java
@PreAuthorize("isAuthenticated()")
public Long submit(ChangeRequestSubmitCommand command, Long actorId) {
    permissionChecker.checkSubmitPermission(actorId, command.environmentId());
    ...
}
```

이유:

- `@PreAuthorize`만으로는 `changeRequestId`가 가리키는 실제 환경까지 검증하기 어렵다.
- 서비스에서 DB 조회 기반으로 대상 리소스를 검증해야 안전하다.

## 4.4 자기 승인 금지 로직 위치

자기 승인 금지 로직은 반드시 서비스 레벨에서 강제한다.

권장 위치:

- `ApprovalService.approve()`
- 내부에서 `SelfApprovalPolicy.validate(requesterId, approverId)`

보조적으로 UI에서도 승인 버튼 비노출 처리 가능하지만, 서버 검증이 최종 기준이다.

---

## 5. 변경 요청 처리 플로우

## 5.1 요청 생성

### 처리 순서

1. 사용자 인증 확인
2. 프로젝트/환경 권한 확인
3. 활성 프로젝트/환경 여부 확인
4. `ChangeRequest` 생성
5. `ChangeRequestRevision` revision `1` 생성
6. 감사 로그 기록

### 서비스 메서드 예시

```java
@Transactional
public Long createDraft(CreateChangeRequestCommand command, Long actorId)
```

### 구현 포인트

- 최초 상태는 `DRAFT`
- `requestNo`는 `CR-YYYYMMDD-SEQ` 형식 권장
- SQL은 draft 상태에서도 revision으로 남긴다

## 5.2 SQL 검증

### 처리 순서

1. 요청 조회
2. 요청자 본인 여부 또는 수정 가능 권한 확인
3. 현재 상태가 `DRAFT` 또는 `CHANGES_REQUESTED`인지 검증
4. SQL 정규화
5. 문법 검증
6. 정책 검증
7. 위험 SQL 분석
8. `ChangeRequestRevision` 추가
9. `ChangeRequest.status = REQUESTED`
10. 감사 로그 기록

### 결과 저장 방식

- `ChangeRequest.currentSql`
- `ChangeRequest.currentSqlHash`
- `ChangeRequestRevision.validationResult`

## 5.3 리뷰 등록

### 처리 순서

1. 대상 요청 조회
2. 리뷰 권한 확인
3. 상태가 `REQUESTED` 또는 `IN_REVIEW` 인지 검증
4. 리뷰 코멘트 저장
5. 요청 상태 전이
   - 검토 시작: `IN_REVIEW`
   - 보완 요청: `CHANGES_REQUESTED`
   - 검토 완료: `REVIEWED`
6. 감사 로그 기록

### 주의점

- 보완 요청 시 코멘트 필수
- 리뷰 시점의 revision 번호를 `reviewedRevisionNo`에 고정

## 5.4 승인/반려

### 승인 처리 순서

1. 대상 요청 조회
2. 승인 권한 확인
3. 상태가 `REVIEWED`인지 확인
4. 자기 승인 금지 검증
5. 승인 정책 충족 여부 확인
6. 최신 SQL hash와 리뷰 대상 revision hash 일치 확인
7. 승인 이력 저장
8. 요청 상태를 `APPROVED`로 변경
9. 감사 로그 기록

### 반려 처리 순서

1. 대상 요청 조회
2. 반려 권한 확인
3. 반려 사유 검증
4. 리뷰 이력 저장
5. 요청 상태를 `REJECTED`로 변경

## 5.5 migration 생성

### 처리 순서

1. `APPROVED` 요청 조회
2. 이미 `MigrationMapping` 존재 여부 확인
3. 승인 SQL hash 기준 재확인
4. Flyway version 생성
5. 파일명 생성
6. SQL 파일 콘텐츠 구성
7. checksum 계산
8. `MigrationMapping` 저장
9. 요청 상태를 `GENERATED`로 변경
10. 감사 로그 기록

### 실패 처리

- 파일 저장 실패 시 DB 저장 롤백
- 이미 저장된 파일이 있으면 orphan cleanup 대상 기록
- append-only 원칙상 재생성은 새 version이 아니라 동일 요청에 대해 한 번만 허용하는 것이 원칙

## 5.6 실행 결과 저장

### 처리 순서

1. `MigrationMapping` 조회
2. 대상 환경 식별
3. 실행 결과 payload 검증
4. `ExecutionHistory` 저장
5. 성공 시 요청 상태 `APPLIED`
6. 실패 시 요청 상태 `FAILED`
7. drift 여부 판정
8. 감사 로그 기록

---

## 6. SQL 검증 전략

## 6.1 기본 문법 검증

MVP에서는 다음 2단계가 현실적이다.

1. SQL 파서 기반 문법 검증
   - 예: JSQLParser 활용 가능
2. PostgreSQL 전용 위험 패턴 보강

주의:

- 완전한 PostgreSQL 실행 가능성 검증은 실제 DB context 없이는 한계가 있다.
- MVP는 문법 유효성과 정책 적합성 중심으로 설계한다.

## 6.2 정책 검증

정책 엔진은 `ApprovalPolicy`를 읽어 다음을 판별한다.

- 다중 statement 허용 여부
- DML 허용 여부
- 특정 키워드 금지 여부
- 운영 환경에서의 제한 여부

## 6.3 위험 SQL 판별

위험 SQL은 차단 또는 경고 레벨로 분리한다.

### 차단 예시

- `DROP DATABASE`
- `TRUNCATE` on `prd`
- `DELETE FROM table` without `WHERE` on `prd`
- `UPDATE table SET ...` without `WHERE` on `prd`
- `ALTER SYSTEM`

### 경고 예시

- `DROP TABLE`
- `ALTER TABLE ... DROP COLUMN`
- 대량 인덱스 재생성
- 장시간 lock 유발 가능 DDL

## 6.4 환경별 제한 정책

| 환경 | 기본 정책 |
|---|---|
| DEV | DDL/DML 허용, 다중 statement 허용 가능 |
| STG | DDL 허용, 위험 DML 일부 제한 |
| PRD | DML 기본 금지 또는 예외 승인, 다중 statement 제한, 무조건 리뷰+승인 필요 |

## 6.5 허용/금지 규칙 예시

### 허용 규칙 예시

- `CREATE TABLE`
- `ALTER TABLE ADD COLUMN`
- `CREATE INDEX`
- 기준 데이터 insert with bounded row count

### 금지 규칙 예시

- `DROP DATABASE`
- `ALTER ROLE`
- `COPY ... PROGRAM`
- 트랜잭션 외부에서 위험한 세션 변경

### 구현 위치

- `SqlSyntaxValidator`
- `SqlPolicyValidator`
- `DangerousSqlDetector`
- `SqlValidationFacade`

---

## 7. Flyway 연계 전략

## 7.1 승인된 요청을 Flyway migration 파일로 생성하는 방식

권장 방식은 `MigrationFileGenerator`가 승인된 SQL을 파일로 생성하고, 파일 메타데이터를 `migration_mappings`에 저장하는 구조다.

저장 위치 옵션:

1. 로컬 파일 시스템 경로
2. Git-managed migration 디렉토리
3. 오브젝트 스토리지

MVP는 애플리케이션이 관리하는 지정 디렉토리 저장이 단순하다.

예:

`/var/app/migrations/{projectCode}/{envCode}/V20260402.0001__add_user_table__cr_123.sql`

## 7.2 버전 생성 규칙

Flyway 버전은 정렬 가능하고 충돌이 적어야 한다.

권장 규칙:

- `yyyyMMdd.NNNN`
- 예: `20260402.0001`

생성 방식:

1. 환경별 당일 최대 sequence 조회
2. `+1`
3. unique constraint로 최종 충돌 방지

동시성 대응:

- `migration_version_sequences` 별도 테이블 사용 또는
- DB advisory lock 사용 권장

## 7.3 파일명 규칙

```text
V{version}__{projectCode}_{envCode}_{slug}__cr_{requestId}.sql
```

예:

```text
V20260402.0001__billing_prd_add_user_table__cr_123.sql
```

## 7.4 checksum 저장 방식

2개의 checksum을 분리 저장한다.

1. `sqlHash`
   - 승인된 SQL 원문 해시
   - SHA-256
2. `fileChecksum`
   - 실제 파일 전체 내용 해시
   - Flyway comment header 포함 후 SHA-256

## 7.5 ChangeRequest와 Flyway migration 매핑 방식

`MigrationMapping`에 다음을 저장한다.

- `change_request_id`
- `flyway_version`
- `file_name`
- `sql_hash`
- `file_checksum`

파일 헤더에도 request ID를 남긴다.

예:

```sql
-- change_request_id: 123
-- request_no: CR-20260402-0012
-- project: BILLING
-- environment: PRD
-- approved_by: admin01
-- approved_at: 2026-04-02T10:15:00Z
```

## 7.6 기존 migration 수정 금지 원칙 반영 방식

1. `MigrationMapping.immutableFlag = true`
2. UI에서 수정 기능 미제공
3. 서비스 레벨에서 수정 API 차단
4. 파일 checksum 재계산 배치로 변조 감지 가능
5. 변경이 필요하면 신규 ChangeRequest → 신규 migration 생성만 허용

---

## 8. 실행 이력 추적 설계

## 8.1 실제 DB 반영 여부 관리 방식

MVP 기준 두 가지 방식이 있다.

1. 수동 등록
   - 운영자가 실행 후 결과 입력
2. 자동 동기화
   - 대상 DB의 `flyway_schema_history`를 읽어 `ExecutionHistory`에 반영

추천:

- MVP는 수동 등록 + 추후 동기화 배치 확장

## 8.2 execution status 저장 방식

권장 enum:

```java
public enum ExecutionStatus {
    PENDING, APPLIED, FAILED, DRIFTED
}
```

상태 기준:

- `PENDING`: 생성됐으나 적용 확인 전
- `APPLIED`: 적용 성공 확인
- `FAILED`: 적용 실패 확인
- `DRIFTED`: 예상 파일과 실제 환경 이력이 불일치

## 8.3 로그/오류 메시지 저장 방식

- `errorCode`: 시스템 표준 코드
- `errorMessage`: 사용자/운영자 가독용 메시지
- `rawLog`: 원본 로그 일부
- 길이 초과 우려 시 별도 로그 저장소 연계 가능

## 8.4 drift 감지 포인트

다음 경우 drift로 간주 가능하다.

1. `migration_mappings`에 있는데 대상 DB `flyway_schema_history`에 없음
2. DB에는 있는데 시스템에 등록되지 않은 version 존재
3. version은 같지만 description 또는 checksum 불일치
4. 순서상 선행 migration 미적용 상태에서 후행 migration 존재

drift 감지는 별도 `ExecutionSyncService` 또는 스케줄러로 수행한다.

---

## 9. 컨트롤러/API 설계

## 9.1 Thymeleaf 서버 렌더링용 Controller

권장 Controller 목록:

| Controller | 역할 |
|---|---|
| `AuthController` | 로그인/로그아웃 |
| `DashboardController` | 대시보드 |
| `ChangeRequestController` | 요청 목록/상세/작성/수정/제출 |
| `ReviewController` | 리뷰 목록/리뷰 등록 |
| `ApprovalController` | 승인 대기/승인/반려 |
| `MigrationController` | migration 목록/상세 |
| `ExecutionController` | 실행 이력 목록/등록 |
| `AdminController` | 프로젝트/환경/사용자/권한 관리 |

## 9.2 폼 전송 구조

### 변경 요청 작성 폼

```java
public record ChangeRequestForm(
    Long projectId,
    Long environmentId,
    String title,
    String description,
    String changeType,
    String sql,
    String rollbackPlan,
    String impactSummary,
    String ticketRef
) {}
```

전송 방식:

- 저장: `POST /change-requests`
- 수정: `POST /change-requests/{id}/edit`
- 제출: `POST /change-requests/{id}/submit`

## 9.3 필요한 경우 내부 API 분리 기준

내부 API 분리가 필요한 경우:

1. SQL 실시간 검증
2. 환경별 정책 조회
3. 권한 기반 동적 목록 조회
4. 운영 연동용 실행 결과 수집

권장 경로:

- `/internal/api/sql/validate`
- `/internal/api/executions/sync`

외부 공개 API가 아니라 서버 내부 또는 운영 배치 용도로 제한한다.

## 9.4 URL 설계 초안

| 기능 | 메서드 | URL |
|---|---|---|
| 로그인 페이지 | GET | `/login` |
| 대시보드 | GET | `/dashboard` |
| 요청 목록 | GET | `/change-requests` |
| 요청 상세 | GET | `/change-requests/{id}` |
| 요청 작성 폼 | GET | `/change-requests/new` |
| 요청 저장 | POST | `/change-requests` |
| 요청 수정 폼 | GET | `/change-requests/{id}/edit` |
| 요청 수정 | POST | `/change-requests/{id}/edit` |
| 요청 제출 | POST | `/change-requests/{id}/submit` |
| 리뷰 대기 목록 | GET | `/reviews/pending` |
| 리뷰 등록 | POST | `/reviews/{changeRequestId}` |
| 승인 대기 목록 | GET | `/approvals/pending` |
| 승인 | POST | `/approvals/{changeRequestId}/approve` |
| 반려 | POST | `/approvals/{changeRequestId}/reject` |
| migration 목록 | GET | `/migrations` |
| migration 상세 | GET | `/migrations/{id}` |
| 실행 이력 목록 | GET | `/executions` |
| 실행 결과 등록 | POST | `/executions/{migrationId}` |
| 사용자 관리 | GET | `/admin/users` |
| 권한 관리 | GET | `/admin/permissions` |
| 프로젝트 관리 | GET | `/admin/projects` |
| 환경 관리 | GET | `/admin/environments` |

---

## 10. 예외 및 트랜잭션 처리

## 10.1 승인 중 동시성 문제

문제:

- 두 Approver가 동시에 같은 요청을 승인할 수 있다.

대응:

1. `ChangeRequest.version`에 `@Version` 적용
2. 승인 시 `select for update` 또는 낙관적 락 예외 처리
3. `status == REVIEWED` 재검증

권장:

- 기본은 낙관적 락
- 충돌 시 사용자에게 "이미 처리된 요청" 메시지 반환

## 10.2 중복 승인 방지

방식:

- 상태 재검증
- `MigrationMapping.change_request_id` 유니크
- 승인 이력은 여러 개일 수 있으나 최종 상태는 1회만 변경 가능

## 10.3 migration 생성 중 실패 처리

트랜잭션 경계:

1. DB row 생성
2. 파일 생성

이 둘은 완전한 단일 트랜잭션이 아니다. 따라서 다음 전략이 필요하다.

권장 전략:

1. 버전 예약
2. 파일 생성
3. 파일 checksum 계산
4. DB insert
5. 실패 시 파일 삭제 시도

또는

1. DB에 `GENERATING` 임시 row 생성
2. 파일 생성
3. 성공 시 `GENERATED`
4. 실패 시 `FAILED`

MVP에서는 두 번째 방식이 운영상 더 추적 가능하다.

## 10.4 상태 전이 무결성 보장

상태 전이는 `ChangeRequestStateMachine` 또는 정책 클래스로 집중 관리한다.

예시:

```java
public void ensureTransition(ChangeRequestStatus from, ChangeRequestStatus to)
```

허용되지 않은 전이는 `InvalidStateTransitionException` 발생.

서비스마다 임의로 상태를 바꾸지 말고, 엔티티 메서드 또는 전이 정책을 통해서만 변경한다.

### 예외 계층 예시

- `BusinessException`
  - `AccessDeniedBusinessException`
  - `InvalidStateTransitionException`
  - `SelfApprovalNotAllowedException`
  - `SqlValidationException`
  - `MigrationGenerationException`
  - `ResourceNotFoundException`

---

## 11. 테스트 전략

## 11.1 단위 테스트

대상:

- `SelfApprovalPolicyTest`
- `ChangeRequestStateMachineTest`
- `SqlPolicyValidatorTest`
- `DangerousSqlDetectorTest`
- `MigrationVersionGeneratorTest`

핵심 검증:

- 상태 전이 허용/차단
- 자기 승인 차단
- 금지 SQL 판별
- 버전 생성 충돌 방지

## 11.2 통합 테스트

도구:

- `@SpringBootTest`
- `@AutoConfigureMockMvc`
- Testcontainers PostgreSQL 권장

대상:

- 요청 생성 → 제출 → 리뷰 → 승인 → migration 생성 전체 플로우
- JPA 매핑과 FK/UK 무결성
- Security + Controller + Service 연계

## 11.3 권한 테스트

시나리오:

1. 권한 없는 환경 선택 차단
2. 리뷰 권한 없는 사용자의 리뷰 POST 차단
3. 승인 권한 없는 사용자의 승인 차단
4. Admin 외 관리 화면 접근 차단

## 11.4 상태 전이 테스트

필수 케이스:

1. `DRAFT -> REQUESTED` 성공
2. `REQUESTED -> APPROVED` 직접 전이 실패
3. `APPROVED -> DRAFT` 실패
4. `GENERATED -> APPROVED` 실패

## 11.5 자기 승인 금지 테스트

필수 케이스:

1. requester == approver 이면 승인 실패
2. UI 버튼 숨김 여부
3. 서버 POST 직접 호출해도 실패

---

## 12. MVP 범위

## 12.1 반드시 먼저 구현할 기능

1. 사용자 로그인과 기본 권한 관리
2. 프로젝트/환경 관리
3. 변경 요청 작성/수정/제출
4. SQL 기본 검증과 정책 검증
5. 리뷰/보완 요청/승인/반려
6. 자기 승인 금지
7. 승인 후 migration 메타 및 파일 생성
8. migration-요청 매핑 조회
9. 실행 결과 수동 등록
10. 감사 로그 저장

## 12.2 후순위 기능

1. SQL 고급 파싱 및 영향도 분석
2. Flyway schema history 자동 동기화
3. 알림 시스템
4. 대시보드 통계 고도화
5. Git 자동 커밋 연계
6. 다단계 승인
7. drift 자동 감지 스케줄러

## 12.3 운영 시 주의점

1. 운영 환경의 DML 허용 여부는 정책으로 강하게 제한해야 한다.
2. migration 저장 디렉토리는 애플리케이션 계정 외 수정 금지로 운영해야 한다.
3. 감사 로그는 업무 데이터와 별도 보존 정책을 둬야 한다.
4. 승인 후 SQL 수정 금지는 DB 레벨과 서비스 레벨 모두에서 보장해야 한다.
5. 기존 운영 DB 온보딩 시 baseline 정책을 별도로 정의해야 한다.

---

## 13. 구현 시작 시 권장 추가 의존성

현재 `build.gradle`에는 최소 의존성만 존재하므로 아래 추가가 필요하다.

```gradle
implementation 'org.springframework.boot:spring-boot-starter-web'
implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'
implementation 'org.springframework.boot:spring-boot-starter-security'
implementation 'org.springframework.boot:spring-boot-starter-validation'
implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
implementation 'org.flywaydb:flyway-core'
implementation 'org.flywaydb:flyway-database-postgresql'
runtimeOnly 'org.postgresql:postgresql'
testImplementation 'org.springframework.security:spring-security-test'
testImplementation 'org.testcontainers:junit-jupiter'
testImplementation 'org.testcontainers:postgresql'
```

선택 의존성:

```gradle
implementation 'com.github.jsqlparser:jsqlparser:5.0'
```

---

## 14. 권장 구현 순서

1. 공통 인프라
   - Security, JPA Auditing, BaseEntity, Exception Handler
2. 권한 모델
   - User, Role, Project, ProjectEnvironment, Permission
3. 변경 요청 모델
   - ChangeRequest, Revision, Review
4. SQL 검증기
5. 승인 서비스
6. migration 생성기
7. 실행 이력과 감사 로그
8. Thymeleaf 화면

이 순서가 가장 리스크가 낮다. 먼저 도메인과 상태 전이를 고정한 뒤 화면을 붙이는 것이 적절하다.
