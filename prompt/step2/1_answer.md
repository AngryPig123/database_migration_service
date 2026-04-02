# 프로젝트 및 DB 환경 관리 서비스 기획/설계 문서

## 1. 도메인 정의

### 1.1 핵심 도메인
- `Project`: 관리 대상 서비스/시스템 단위
- `DbEnvironment`: 프로젝트에 속한 DB 실행 환경 단위
- `User`: 시스템 사용자
- `Permission`: 사용자의 프로젝트/환경 접근 권한
- `Role`: 권한 묶음 정의용 역할

### 1.2 관계 정의
- 하나의 `Project` 는 여러 `DbEnvironment` 를 가진다. `Project 1 : N DbEnvironment`
- 하나의 `User` 는 여러 `Project` 및 `DbEnvironment` 에 권한을 가질 수 있다.
- 하나의 `Permission` 은 특정 `User` 와 특정 `Project` 또는 `DbEnvironment` 에 연결된다.
- `DbEnvironment` 는 반드시 하나의 `Project` 에 종속된다.
- 권한은 프로젝트 레벨과 환경 레벨로 구분된다.

### 1.3 ERD 설명

```text
User
- user_id PK
- login_id UK
- user_name
- email
- status
- use_yn
- created_at
- updated_at

Project
- project_id PK
- project_code UK
- project_name
- description
- use_yn
- created_at
- updated_at

DbEnvironment
- environment_id PK
- project_id FK -> Project.project_id
- env_code
- env_name
- db_type
- host
- port
- db_name
- username
- password_enc
- description
- use_yn
- created_at
- updated_at

Role
- role_id PK
- role_code UK
- role_name
- description
- use_yn

Permission
- permission_id PK
- user_id FK -> User.user_id
- project_id FK -> Project.project_id nullable
- environment_id FK -> DbEnvironment.environment_id nullable
- role_id FK -> Role.role_id
- can_view
- can_manage
- can_connect_test
- use_yn
- created_at
- updated_at
```

### 1.4 ERD 규칙
- `Permission.project_id` 만 존재하고 `environment_id` 가 없으면 프로젝트 단위 권한
- `Permission.environment_id` 가 존재하면 환경 단위 권한
- `environment_id` 가 존재하는 경우 해당 환경의 `project_id` 와 `Permission.project_id` 는 동일해야 함
- `use_yn='N'` 인 데이터는 기본 조회 제외

---

## 2. 권한 모델 정의

### 2.1 권한 모델 선택
선택: `RBAC + Resource Scope` 혼합 모델

이유:
- 단순 RBAC 만으로는 프로젝트별/환경별 세밀한 제어가 어렵다.
- 완전한 Resource 기반 권한만 쓰면 운영 복잡도가 커진다.
- 따라서 `Role` 로 행위 범주를 정의하고, `Project/DbEnvironment` 에 권한을 매핑하는 구조가 적절하다.

### 2.2 권한 구조
권한은 다음 두 축으로 관리한다.
- 역할 축: `ADMIN`, `PROJECT_MANAGER`, `PROJECT_VIEWER`, `ENV_OPERATOR`, `ENV_VIEWER`
- 자원 축: `Project`, `DbEnvironment`

### 2.3 권한 부여 단위

| 구분 | 설명 |
|---|---|
| 시스템 권한 | 전체 서비스 관리 권한 |
| 프로젝트 권한 | 특정 프로젝트에 대한 조회/관리 권한 |
| 환경 권한 | 특정 DB 환경에 대한 조회/접속 테스트/관리 권한 |

### 2.4 예시 역할

| 역할 | 프로젝트 조회 | 프로젝트 수정 | 환경 조회 | 환경 수정 | 접속 테스트 | 권한 관리 |
|---|---|---|---|---|---|---|
| ADMIN | Y | Y | Y | Y | Y | Y |
| PROJECT_MANAGER | Y | Y | Y | Y | Y | N |
| PROJECT_VIEWER | Y | N | Y | N | N | N |
| ENV_OPERATOR | N | N | Y | N | Y | N |
| ENV_VIEWER | N | N | Y | N | N | N |

### 2.5 권한 체크 기준
- 프로젝트 조회: 사용자에게 해당 프로젝트 권한 존재 여부
- 환경 조회: 사용자에게 해당 환경 또는 상위 프로젝트 권한 존재 여부
- 접속 테스트: 환경 단위 `can_connect_test=Y`
- 프로젝트 수정: 프로젝트 단위 `can_manage=Y` 또는 `ADMIN`
- 권한 변경: `ADMIN` 만 가능

---

## 3. 기능 정의

### 3.1 프로젝트 관리
- 프로젝트 생성
- 프로젝트 목록 조회
- 프로젝트 상세 조회
- 프로젝트 수정
- 프로젝트 논리 삭제

### 3.2 DB 환경 관리
- 환경 생성
- 환경 목록 조회
- 환경 상세 조회
- 환경 수정
- 환경 논리 삭제
- DB 접속 테스트 수행
- 프로젝트별 환경 목록 조회

### 3.3 사용자 권한 관리
- 사용자 목록 조회
- 사용자별 권한 조회
- 사용자에게 프로젝트 권한 부여
- 사용자에게 환경 권한 부여
- 권한 수정
- 권한 회수
- 권한 논리 삭제

---

## 4. 정책 정의

### 4.1 USE_YN 기반 논리 삭제 정책
- 모든 주요 엔티티는 `USE_YN` 컬럼 보유
- 삭제 시 물리 삭제 대신 `USE_YN='N'` 처리
- 기본 조회는 `USE_YN='Y'` 만 포함
- 하위 엔티티 존재 시 상위 엔티티 삭제는 정책적으로 제한 가능
- 감사 추적을 위해 삭제 이력은 유지

### 4.2 권한 체크 정책
- 모든 API 및 화면 진입 시 서버에서 권한 체크
- UI 버튼 숨김은 보조 수단, 최종 통제는 서버
- 프로젝트 권한이 있다고 환경 관리 권한이 자동 부여되지는 않음
- 단, 조회는 프로젝트 상위 권한으로 환경 조회 허용 가능

### 4.3 DB 접속 테스트 정책
- 테스트 대상은 `DbEnvironment`
- 실제 테스트는 서버에서 JDBC 연결 시도
- 비밀번호는 복호화 후 사용, 응답에는 절대 노출 금지
- 결과는 `성공/실패`, `응답 시간`, `오류 메시지` 정도만 반환
- 접속 테스트는 `can_connect_test=Y` 사용자만 수행 가능
- 운영 환경은 필요 시 추가 승인 또는 제한 정책 적용 가능

---

## 5. API 명세 초안

### 5.1 프로젝트 API

#### 프로젝트 생성
- `POST /api/projects`

Request
```json
{
  "projectCode": "BILLING",
  "projectName": "Billing Service",
  "description": "결제 시스템"
}
```

Response
```json
{
  "projectId": 1,
  "projectCode": "BILLING",
  "projectName": "Billing Service",
  "useYn": "Y"
}
```

#### 프로젝트 목록 조회
- `GET /api/projects`

Response
```json
{
  "items": [
    {
      "projectId": 1,
      "projectCode": "BILLING",
      "projectName": "Billing Service",
      "useYn": "Y"
    }
  ],
  "totalCount": 1
}
```

#### 프로젝트 상세 조회
- `GET /api/projects/{projectId}`

#### 프로젝트 수정
- `PUT /api/projects/{projectId}`

Request
```json
{
  "projectName": "Billing Platform",
  "description": "결제 플랫폼"
}
```

#### 프로젝트 삭제
- `DELETE /api/projects/{projectId}`

Response
```json
{
  "projectId": 1,
  "useYn": "N"
}
```

### 5.2 DB 환경 API

#### 환경 생성
- `POST /api/projects/{projectId}/environments`

Request
```json
{
  "envCode": "DEV",
  "envName": "개발 환경",
  "dbType": "POSTGRESQL",
  "host": "10.0.0.10",
  "port": 5432,
  "dbName": "billing_dev",
  "username": "dev_user",
  "password": "******",
  "description": "개발용 DB"
}
```

Response
```json
{
  "environmentId": 10,
  "projectId": 1,
  "envCode": "DEV",
  "envName": "개발 환경",
  "useYn": "Y"
}
```

#### 환경 목록 조회
- `GET /api/projects/{projectId}/environments`

#### 환경 상세 조회
- `GET /api/environments/{environmentId}`

#### 환경 수정
- `PUT /api/environments/{environmentId}`

#### 환경 삭제
- `DELETE /api/environments/{environmentId}`

#### DB 접속 테스트
- `POST /api/environments/{environmentId}/connection-test`

Response
```json
{
  "environmentId": 10,
  "success": true,
  "message": "Connection successful",
  "elapsedMs": 132
}
```

실패 예시
```json
{
  "environmentId": 10,
  "success": false,
  "message": "Connection refused",
  "elapsedMs": 2100
}
```

### 5.3 사용자 권한 API

#### 사용자 목록 조회
- `GET /api/users`

#### 사용자 권한 조회
- `GET /api/users/{userId}/permissions`

Response
```json
{
  "userId": 100,
  "permissions": [
    {
      "permissionId": 1000,
      "projectId": 1,
      "environmentId": 10,
      "roleCode": "ENV_OPERATOR",
      "canView": true,
      "canManage": false,
      "canConnectTest": true,
      "useYn": "Y"
    }
  ]
}
```

#### 권한 부여
- `POST /api/users/{userId}/permissions`

Request
```json
{
  "projectId": 1,
  "environmentId": 10,
  "roleCode": "ENV_OPERATOR",
  "canView": true,
  "canManage": false,
  "canConnectTest": true
}
```

#### 권한 수정
- `PUT /api/users/{userId}/permissions/{permissionId}`

#### 권한 회수
- `DELETE /api/users/{userId}/permissions/{permissionId}`

---

## 6. 화면 구조 정의

### 6.1 메뉴 구조

```text
대시보드
프로젝트 관리
 ├─ 프로젝트 목록
 ├─ 프로젝트 상세
 └─ DB 환경 관리
사용자 권한 관리
 ├─ 사용자 목록
 ├─ 사용자 상세
 └─ 권한 매핑 관리
```

### 6.2 화면 구조도

```text
[로그인]
   ↓
[대시보드]
   ├─ [프로젝트 목록]
   │     └─ [프로젝트 상세]
   │            ├─ [환경 목록]
   │            ├─ [환경 생성/수정]
   │            └─ [DB 접속 테스트]
   └─ [사용자 권한 관리]
         ├─ [사용자 목록]
         ├─ [사용자 권한 조회]
         └─ [권한 부여/수정]
```

### 6.3 User Flow

#### 프로젝트 관리자 흐름
1. 로그인
2. 프로젝트 목록 조회
3. 프로젝트 선택
4. 프로젝트 상세에서 환경 생성/수정
5. 환경 접속 테스트 수행

#### 권한 관리자 흐름
1. 로그인
2. 사용자 권한 관리 메뉴 진입
3. 사용자 선택
4. 프로젝트/환경 권한 부여
5. 저장

#### 일반 사용자 흐름
1. 로그인
2. 자신이 권한 있는 프로젝트만 조회
3. 환경 상세 조회
4. 허용된 경우 접속 테스트 실행

---

# 산출물

## A. ERD

```text
User 1 --- N Permission N --- 1 Role
Project 1 --- N DbEnvironment
User 1 --- N Permission
Project 1 --- N Permission
DbEnvironment 1 --- N Permission

제약:
- Permission.environment_id 가 존재하면 Permission.project_id 도 필수
- DbEnvironment.project_id = Permission.project_id 일치 필요
- 모든 엔티티는 use_yn 보유
```

## B. API 명세
- 프로젝트 API
- DB 환경 API
- 사용자 권한 API
- DB 접속 테스트 API

## C. 화면 구조도
- 대시보드
- 프로젝트 목록/상세
- 환경 관리
- 사용자 권한 관리

## D. 권한 정책 정의서
- 모델: RBAC + Resource Scope
- 관리 단위: Project, DbEnvironment
- 강제 위치: 서버
- 논리 삭제: USE_YN 기반
- 접속 테스트: 권한 사용자만 수행

---

## 권장 추가 설계 포인트
- 감사 로그 테이블 별도 설계
- 접속 정보 암호화 저장
- 운영 환경 접속 테스트 제한 정책
- 권한 변경 이력 관리
- 다중 프로젝트 소속 사용자 검색 최적화

원하면 다음 단계로 이어서 작성할 수 있다.
1. PostgreSQL DDL 초안
2. Spring Boot 엔티티/리포지토리 설계
3. API Swagger 형식 명세
4. 관리자 UI 화면 상세 기획서
