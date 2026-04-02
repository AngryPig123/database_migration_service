# DB 마이그레이션 관리 서비스 기획 산출물 업데이트

## 0. 문서 목적

본 문서는 기존 PM 설계(`prompt/step2/1_answer.md`)를 기준으로 아래 변경 요구사항을 반영한 실행 가능한 수준의 기획 산출물이다.

- DB Environment 생성 시 실 DB 연결 테스트 기능 반영
- DB Environment 중복 생성 방지 정책 반영
- DB Environment 수정/삭제 정책 반영
- Dashboard 시각화 정책 반영
- 변경 요청 등록 화면의 항목별 inline validation 정책 반영

본 문서는 기능 명세, 화면 기획, 정책, 사용자 흐름, API 초안, 데이터 정책, FE/BE 협업 기준까지 포함한다.

---

## 1. 수정 반영된 기능 명세서

## 1.1 DB Environment 생성

### 목적
- 프로젝트에 속한 DB 환경 정보를 등록한다.
- 등록 전 실제 연결 가능 여부를 검증해 잘못된 접속 정보 저장을 방지한다.

### 화면 위치
- `프로젝트 상세 > DB Environment 관리 영역 > DB Environment 생성 폼`

### 주요 입력 항목

| 항목 | 타입 | 필수 | 설명 |
|---|---|---|---|
| 환경명 | 문자열 | Y | 사용자 표시명 |
| 설명 | 문자열 | N | 환경 설명 |
| DB Type | 선택 | Y | 예: PostgreSQL |
| Host | 문자열 | Y | DB 서버 호스트 |
| Port | 숫자 | Y | DB 포트 |
| DB Name | 문자열 | Y | DB 이름 |
| Username | 문자열 | Y | 접속 계정 |
| Password | 비밀번호 | Y | 접속 비밀번호 |

### 버튼 구성

| 버튼 | 위치 | 역할 |
|---|---|---|
| `Test Connection` | 접속 정보 입력 영역 하단 | 현재 입력값으로 연결 테스트 수행 |
| `Create DB Environment` | 폼 하단 | 저장 전 중복/연결 유효성 확인 후 등록 |
| `Cancel` | 폼 하단 | 입력 취소 |

### 상세 동작

#### 1. 수동 Test Connection
1. 사용자가 접속 정보 입력
2. `Test Connection` 클릭
3. 시스템이 현재 입력값으로 실 DB 연결 시도
4. 결과를 폼 우측 또는 버튼 하단 상태 박스에 표시
   - 성공: `Connection successful`
   - 실패: 실패 사유 메시지

#### 2. 저장 시 자동 검증
1. 사용자가 `Create DB Environment` 클릭
2. 시스템은 아래 순서로 검증
   - 필수값 검증
   - 형식 검증
   - 중복 환경 검증
   - 실 DB 연결 검증
3. 모두 통과 시 등록
4. 등록 후 목록에 즉시 반영

### 정상 흐름
1. 프로젝트 상세 진입
2. DB Environment 생성 폼 입력
3. `Test Connection` 성공 확인
4. `Create DB Environment` 클릭
5. 중복 없음 + 연결 가능
6. 생성 완료 메시지 노출
7. DB Environment 목록에 추가

### 예외 흐름

| 예외 유형 | 발생 시점 | 처리 방식 | 사용자 메시지 |
|---|---|---|---|
| 필수값 누락 | Test/Create 시 | API 호출 전 차단 | `Host는 필수 입력 항목입니다.` |
| 형식 오류 | Test/Create 시 | API 호출 전 차단 | `Port는 1~65535 범위의 숫자여야 합니다.` |
| 중복 환경 | Create 시 | 저장 차단 | `동일한 DB Type/Host/Port/DB Name 조합의 환경이 이미 존재합니다.` |
| 연결 실패 | Test/Create 시 | 저장 차단 | `DB 연결에 실패했습니다. 접속 정보를 확인해 주세요.` |
| 권한 없음 | 화면 진입/저장 시 | 접근 차단 | `DB Environment 생성 권한이 없습니다.` |

### 제약 사항
- 저장 시점에 Test Connection을 통과하지 못하면 생성 불가
- 동일한 DB Type/Host/Port/DB Name 조합은 1개만 허용
- 삭제된 환경(`USE_YN='N'`)은 기본 목록에서 제외되며, 중복 검사 대상에서는 제외하지 않는 것을 기본안으로 정의

## 1.2 DB Environment 중복 생성 방지

### 목적
- 동일 DB 인스턴스를 중복 등록하는 운영 실수를 방지한다.

### 중복 판단 기준

아래 4개 값이 모두 동일하면 동일 DB Environment로 간주한다.

1. `DB Type`
2. `Host`
3. `Port`
4. `DB Name`

### 검증 시점

| 시점 | 수행 여부 | 설명 |
|---|---|---|
| 입력 중 실시간 | N | MVP 범위에서는 미적용 |
| Test Connection 클릭 시 | N | 연결 확인만 수행, 중복 검사는 하지 않음 |
| Create 시 | Y | 저장 직전 필수 수행 |
| Update 시 | Y | 수정된 값 기준으로 재검사 |

### 정상 흐름
1. 사용자가 DB Environment 등록 정보 입력
2. 저장 클릭
3. 시스템이 중복 조회
4. 중복 없음
5. 다음 검증으로 진행

### 예외 흐름
1. 저장 클릭
2. 시스템이 활성/비활성 포함 전체 환경 중 동일 조합 존재 확인
3. 동일 조합 발견
4. 저장 중단
5. 해당 필드 하단 및 폼 상단 안내 영역에 메시지 표시

### 사용자 메시지 정책
- Host, Port, DB Name 중 관련 필드 하단 공통 메시지 표시
- 폼 상단 요약 메시지 추가 가능

예시:
- `동일한 DB Type/Host/Port/DB Name 조합의 DB Environment가 이미 등록되어 있습니다.`

### 제약 사항
- 논리 삭제된 환경도 동일 자원 재등록을 막기 위해 중복 검사 대상에 포함하는 것을 기본 정책으로 한다.
- 단, 운영 정책상 재등록 허용이 필요하면 `복구` 기능으로 분리하고 신규 생성은 허용하지 않는다.

## 1.3 DB Environment 수정

### 목적
- 이미 등록된 환경의 설명 또는 접속 정보를 변경한다.

### 화면 위치
- `프로젝트 상세 > DB Environment 목록 > 행 단위 Edit 버튼`
- 또는 `DB Environment 상세/편집 모달`

### 수정 가능 항목

| 항목 | 수정 가능 여부 |
|---|---|
| 환경명 | Y |
| 설명 | Y |
| DB Type | Y |
| Host | Y |
| Port | Y |
| DB Name | Y |
| Username | Y |
| Password | Y |

### 버튼 구성

| 버튼 | 역할 |
|---|---|
| `Test Connection` | 수정된 값으로 연결 가능 여부 확인 |
| `Update DB Environment` | 중복/연결 검증 후 저장 |
| `Cancel` | 편집 취소 |

### 상세 동작
1. 기존 값 로드
2. 사용자가 수정
3. `Test Connection` 클릭 가능
4. `Update DB Environment` 클릭 시
   - 필수값 검증
   - 형식 검증
   - 중복 환경 검증
   - 연결 테스트 재확인
5. 통과 시 수정 완료

### 정상 흐름
1. Edit 클릭
2. 값 수정
3. 연결 테스트 성공
4. 저장
5. 목록 반영

### 예외 흐름

| 예외 | 처리 |
|---|---|
| 수정 권한 없음 | Edit 버튼 비노출 + 서버 403 |
| 자기 자신과 동일 row 외 다른 환경과 중복 | 저장 차단 |
| 연결 실패 | 저장 차단 |

### 제약 사항
- 수정 저장 시에도 Test Connection 성공 상태가 필요
- 중복 검사는 자기 자신 row는 제외하고 수행

## 1.4 DB Environment 삭제

### 목적
- 더 이상 사용하지 않는 DB Environment를 운영 목록에서 제외한다.

### 삭제 정의
- 실제 DB 서버/DB 인스턴스를 삭제하는 기능이 아니다.
- 서비스 내부 관리 목록에서 제외하는 논리 삭제다.

### 화면 위치
- `프로젝트 상세 > DB Environment 목록 > Delete 버튼`

### 삭제 동작
1. 사용자가 Delete 클릭
2. 확인 모달 표시
3. 확인 시 `USE_YN='N'` 업데이트
4. 기본 목록에서 즉시 제외

### 정상 흐름
1. Delete 클릭
2. 삭제 확인
3. 삭제 완료 메시지 노출
4. 리스트에서 제거

### 예외 흐름

| 예외 | 처리 방식 | 메시지 |
|---|---|---|
| 삭제 권한 없음 | 버튼 비노출/서버 차단 | `DB Environment 삭제 권한이 없습니다.` |
| 이미 삭제됨 | 요청 무시 또는 409 | `이미 삭제된 DB Environment입니다.` |

### 수정/삭제 가능 조건 및 권한 정책

| 기능 | 권한 기준 |
|---|---|
| 생성 | 해당 프로젝트 `WRITE` 이상 |
| 수정 | 해당 환경 또는 상위 프로젝트 `WRITE` 이상 |
| 삭제 | 해당 환경 또는 상위 프로젝트 `ADMIN` 권한 권장, 최소 `WRITE` 여부는 정책 선택 가능 |
| 연결 테스트 | 해당 환경 또는 상위 프로젝트 `WRITE` 이상 |

기본안:
- 생성/수정/연결 테스트: `WRITE` 이상
- 삭제: `ADMIN`

### 리스트 노출 정책
- 기본 조회는 `USE_YN='Y'`
- 삭제된 항목은 일반 목록에서 미노출
- 관리자 전용 필터에서만 `Deleted 포함` 조회 가능하도록 확장 가능

## 1.5 Dashboard

### 목적
- 프로젝트, DB 환경, 변경 요청, 실행 이력의 운영 현황을 시계열로 확인한다.

### 차트 라이브러리
- `chart.js`

### 그래프 유형
- 모든 차트 기본 유형: `Line Chart`

### 제공 차트

| 차트명 | 목적 | X축 | Y축 | 기본 기간 | 필터 |
|---|---|---|---|---|---|
| 프로젝트별 현황 | 기간 중 프로젝트 활동 추이 | 날짜 | 프로젝트별 변경 요청 수 | 최근 30일 | 프로젝트 다중 선택 |
| DB 환경별 현황 | 환경별 활동 추이 | 날짜 | 환경별 연결 테스트/실행 수 | 최근 30일 | 프로젝트, 환경 |
| 변경 요청 현황 | 요청 생성/승인/반려 추이 | 날짜 | 요청 건수 | 최근 30일 | 프로젝트, 상태 |
| 실행 이력 현황 | 실행 성공/실패 추이 | 날짜 | 실행 건수 | 최근 30일 | 프로젝트, 환경, 결과 |

### 상세 정의

#### 프로젝트별 현황
- X축: 일자(`YYYY-MM-DD`)
- Y축: 해당 일자의 변경 요청 생성 건수
- 선 단위: 프로젝트별

#### DB 환경별 현황
- X축: 일자
- Y축: 해당 일자의 DB 환경 관련 이벤트 수
- 기본 지표: 연결 테스트 수
- 확장 지표: 실행 이력 수
- 선 단위: DB Environment별

#### 변경 요청 현황
- X축: 일자
- Y축: 요청 건수
- 선 분리:
  - 생성
  - 승인
  - 반려

#### 실행 이력 현황
- X축: 일자
- Y축: 실행 건수
- 선 분리:
  - 성공
  - 실패

### Dashboard 필터

| 필터 | 필수 여부 | 설명 |
|---|---|---|
| 기간 | Y | 최근 7일/30일/90일/사용자 지정 |
| 프로젝트 | N | 전체 또는 특정 프로젝트 |
| DB 환경 | N | 프로젝트 선택 시 하위 환경 |
| 상태 | N | 변경 요청/실행 이력 상태 |

### Dashboard 정상 흐름
1. 대시보드 진입
2. 기본 기간 30일 로드
3. 차트 4종 렌더링
4. 필터 변경 시 재조회

### Dashboard 예외 흐름

| 예외 | 처리 |
|---|---|
| 기간 데이터 없음 | 빈 그래프 + `조회된 데이터가 없습니다.` |
| 필터 조합 오류 | 필터 영역 하단 메시지 |
| 권한 없는 프로젝트 선택 | 필터 옵션에서 제외 |

## 1.6 변경 요청 등록 - 항목별 validation

### 목적
- 검증 실패 메시지를 필드별로 바로 보여줘 사용자가 빠르게 수정할 수 있도록 한다.

### 기본 원칙
- 글로벌 에러 배너 대신 각 입력 구성요소 아래 inline validation 표시
- 복합 정책 오류는 관련 필드 모두에 표시
- 서버 검증 결과도 동일 위치에 매핑

### 필드별 오류 정책

| 필드 | 오류 유형 | 메시지 위치 | 예시 메시지 |
|---|---|---|---|
| 프로젝트 | 필수값 | 필드 하단 | `프로젝트를 선택해 주세요.` |
| DB 환경 | 필수값/권한 없음 | 필드 하단 | `접근 가능한 DB 환경을 선택해 주세요.` |
| 제목 | 필수값/길이 초과 | 필드 하단 | `제목은 1~100자 이내여야 합니다.` |
| 설명 | 필수값 | 필드 하단 | `변경 목적을 입력해 주세요.` |
| SQL 본문 | 필수값 | SQL textarea 하단 | `SQL을 입력해 주세요.` |
| SQL 본문 | 문법 오류 | SQL textarea 하단 | `SQL 문법이 올바르지 않습니다. 3행 근처를 확인해 주세요.` |
| SQL 본문 | 정책 위반 | SQL textarea 하단 | `운영 환경에서는 다중 statement가 허용되지 않습니다.` |
| 롤백 계획 | 필수값 | 필드 하단 | `롤백 계획을 입력해 주세요.` |
| 변경 유형 | 필수값 | 필드 하단 | `변경 유형을 선택해 주세요.` |

### 검증 시점

| 시점 | 검증 범위 |
|---|---|
| blur | 필수값/형식 오류 |
| 제출 버튼 클릭 | 전체 필드 + 정책 검증 + SQL 검증 |
| 서버 응답 후 | 서버 기준 최종 오류를 필드별 매핑 |

### 정상 흐름
1. 입력
2. `검증 후 제출` 클릭
3. 서버 검증 통과
4. 제출 완료

### 예외 흐름
1. 제출 클릭
2. 특정 필드 오류 발생
3. 해당 필드 하단 메시지 출력
4. 포커스를 첫 오류 필드로 이동

### 제약 사항
- SQL 관련 오류는 반드시 SQL 박스 바로 아래 표시
- 복합 정책 오류는 SQL 필드 기준으로 노출

---

## 2. 화면별 상세 기획서

## 2.1 메뉴 구조도

```text
대시보드
프로젝트 관리
 ├─ 프로젝트 목록
 ├─ 프로젝트 상세
 └─ DB Environment 관리
변경 요청 관리
 ├─ 변경 요청 목록
 └─ 변경 요청 등록
실행 이력
권한 관리
 ├─ 사용자 권한 설정
 └─ 권한 설명
```

## 2.2 프로젝트 목록 화면

### 목적
- 프로젝트 생성 및 프로젝트 리스트 조회

### 주요 영역
- 프로젝트 생성 폼
- 프로젝트 리스트 테이블

### 주요 액션
- `프로젝트 생성`
- 프로젝트 상세 이동

## 2.3 프로젝트 상세 / DB Environment 관리 화면

### 목적
- 특정 프로젝트 하위 DB Environment 생성/수정/삭제/연결 테스트

### 주요 영역
- 프로젝트 정보 헤더
- DB Environment 생성/수정 폼
- DB Environment 리스트
- 각 row의 `Test Connection`, `Edit`, `Delete`

### 연결 테스트 UX
- `Test Connection` 클릭 시 row 단위 로딩 표시
- 결과 영역에 성공/실패 메시지 표시
- 실패 메시지는 가능한 실제 원인을 사용자 친화적으로 노출
  - 예: `인증 실패`, `호스트에 연결할 수 없음`, `타임아웃`

### 삭제 UX
- Delete 클릭
- 확인 모달
- `이 작업은 서비스 목록에서 환경을 제외하며, 실제 DB는 삭제하지 않습니다.` 문구 표시

## 2.4 Dashboard 화면

### 목적
- 운영 현황 시계열 확인

### 주요 영역
- 기간 필터
- 프로젝트/환경 필터
- 차트 4종

### 차트 배치
- 2 x 2 카드 배치
  - 좌상: 프로젝트별 현황
  - 우상: DB 환경별 현황
  - 좌하: 변경 요청 현황
  - 우하: 실행 이력 현황

## 2.5 변경 요청 등록 화면

### 목적
- 변경 요청 작성 및 검증 후 제출

### 주요 영역
- 기본 정보 입력
- SQL 입력
- 롤백 계획
- 검증 후 제출 버튼

### Validation UX
- 모든 오류는 필드 아래에 inline 표시
- SQL 오류는 SQL textarea 하단 고정 영역에 표시
- 첫 오류 필드 자동 포커스

## 2.6 권한 관리 화면

### 목적
- 유저별 프로젝트/DB Environment 접근 권한 설정

### 주요 영역
- 사용자 선택 드롭다운
- 프로젝트 선택
- 환경 선택
- 권한 레벨 선택
- 현재 권한 테이블

## 2.7 권한 설명 화면

### 목적
- READ / WRITE / ADMIN 의미를 운영자에게 명확히 전달

### 주요 내용
- 권한별 허용 기능 설명표

---

## 3. 사용자 흐름도

## 3.1 DB Environment 생성 -> 테스트 -> 저장

```text
프로젝트 상세 진입
 -> DB Environment 생성 폼 입력
 -> Test Connection 클릭
 -> 성공 결과 확인
 -> Create 클릭
 -> 중복 검증
 -> 저장 성공
 -> 목록 반영
```

### 실패 흐름

```text
Create 클릭
 -> 중복 검증 실패
 -> Host/Port/DB Name 하단 메시지 표시
 -> 저장 중단
```

```text
Create 클릭
 -> 중복 없음
 -> 연결 테스트 실패
 -> 접속 정보 영역 하단 실패 메시지 표시
 -> 저장 중단
```

## 3.2 DB Environment 수정

```text
프로젝트 상세
 -> Edit 클릭
 -> 기존 정보 수정
 -> Test Connection
 -> Update 클릭
 -> 중복/연결 검증
 -> 저장
```

## 3.3 DB Environment 삭제

```text
프로젝트 상세
 -> Delete 클릭
 -> 삭제 확인 모달
 -> 논리 삭제 수행
 -> 리스트에서 제외
```

## 3.4 변경 요청 등록 -> 검증 실패 -> 항목별 메시지 표시

```text
변경 요청 등록 화면
 -> 입력
 -> 검증 후 제출 클릭
 -> 서버 검증 실패
 -> 각 필드 하단 오류 메시지 노출
 -> 첫 오류 필드 포커스
```

## 3.5 Dashboard 필터/조회 흐름

```text
대시보드 진입
 -> 기본 30일 조회
 -> 기간 변경
 -> 프로젝트 필터 선택
 -> 환경 필터 선택
 -> Apply
 -> 차트 재렌더링
```

---

## 4. 검증 및 예외 처리 정책서

## 4.1 DB Environment 중복 판단 정책

### 대상 컬럼
- `db_type`
- `host`
- `port`
- `db_name`

### 정책
- 4개 값이 모두 동일하면 중복
- `USE_YN='N'` 포함 전체 데이터 기준으로 중복 검사
- 수정 시 자기 자신 row는 제외

## 4.2 Test Connection 수행 정책

### 수행 시점
- 사용자가 `Test Connection` 버튼 클릭할 때
- `Create DB Environment` 클릭할 때
- `Update DB Environment` 클릭할 때

### 표시 방식

| 결과 | 표시 위치 | 표현 |
|---|---|---|
| 성공 | 버튼 하단/결과 배지 | 초록 상태 메시지 + 응답 시간 |
| 실패 | 버튼 하단/결과 배지 | 빨강 상태 메시지 + 실패 원인 |

## 4.3 삭제 정책

### 정책
- `USE_YN='N'` 로 논리 삭제
- 물리 삭제 미지원
- 실제 DB 인스턴스와 무관

### 노출 제외 기준
- 기본 목록은 `USE_YN='Y'` 만 조회
- 삭제 후 즉시 일반 리스트 미노출

## 4.4 권한별 수행 가능 기능

| 기능 | READ | WRITE | ADMIN |
|---|---|---|---|
| 프로젝트 조회 | Y | Y | Y |
| 프로젝트 생성 | N | N | Y |
| DB Environment 조회 | Y | Y | Y |
| DB Environment 생성 | N | Y | Y |
| DB Environment 수정 | N | Y | Y |
| DB Environment 삭제 | N | N | Y |
| DB 연결 테스트 | N | Y | Y |
| 권한 설정 | N | N | Y |

## 4.5 변경 요청 필드별 에러 메시지 정책

### 필수값
- 해당 입력 필드 하단

### 형식 오류
- 해당 입력 필드 하단

### 정책 위반
- 관련 필드 하단
- SQL 정책은 SQL 필드 하단

### 서버 검증 오류
- 동일 위치 재노출

---

## 5. Dashboard 지표 정의서

## 5.1 공통 기준

- 기본 조회 기간: 최근 30일
- 최소 집계 단위: 일(day)
- 필터: 프로젝트, 환경, 상태, 기간
- 차트 라이브러리: Chart.js
- 차트 타입: 선 그래프

## 5.2 지표 상세

### 프로젝트별 현황
- X축: 날짜
- Y축: 일별 변경 요청 수
- 데이터셋: 프로젝트별

### DB 환경별 현황
- X축: 날짜
- Y축: 일별 DB 환경 이벤트 수
- 기본안: 연결 테스트 건수
- 데이터셋: 환경별

### 변경 요청 현황
- X축: 날짜
- Y축: 요청 건수
- 데이터셋:
  - 생성
  - 승인
  - 반려

### 실행 이력 현황
- X축: 날짜
- Y축: 실행 건수
- 데이터셋:
  - 성공
  - 실패

## 5.3 필터 기준

| 필터 | 설명 |
|---|---|
| 기간 | 7/30/90일, 사용자 지정 |
| 프로젝트 | 전체 또는 특정 프로젝트 |
| DB 환경 | 선택 프로젝트 하위 환경 |
| 상태 | 변경 요청/실행 상태 |

---

## 6. API 초안 명세

## 6.1 DB Environment 생성

### `POST /api/projects/{projectId}/environments`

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

에러 예시
```json
{
  "code": "DUPLICATE_DB_ENVIRONMENT",
  "message": "동일한 DB Type/Host/Port/DB Name 조합의 환경이 이미 존재합니다.",
  "fieldErrors": {
    "host": "중복 환경",
    "port": "중복 환경",
    "dbName": "중복 환경"
  }
}
```

## 6.2 DB Environment 수정

### `PUT /api/environments/{environmentId}`

Request
```json
{
  "envName": "개발 환경 A",
  "dbType": "POSTGRESQL",
  "host": "10.0.0.10",
  "port": 5432,
  "dbName": "billing_dev",
  "username": "dev_user",
  "password": "******",
  "description": "수정된 설명"
}
```

## 6.3 DB Environment 삭제(논리 삭제)

### `DELETE /api/environments/{environmentId}`

Response
```json
{
  "environmentId": 10,
  "useYn": "N"
}
```

## 6.4 DB Connection Test

### `POST /api/environments/connection-test`

Request
```json
{
  "dbType": "POSTGRESQL",
  "host": "10.0.0.10",
  "port": 5432,
  "dbName": "billing_dev",
  "username": "dev_user",
  "password": "******"
}
```

Response
```json
{
  "success": true,
  "message": "Connection successful",
  "elapsedMs": 132
}
```

실패 응답
```json
{
  "success": false,
  "message": "Authentication failed",
  "elapsedMs": 2100
}
```

비고:
- 생성 전/수정 전 임시 입력값 테스트를 위해 환경 ID 없이도 호출 가능한 API를 기본안으로 정의

## 6.5 Dashboard 조회

### `GET /api/dashboard?from=2026-04-01&to=2026-04-30&projectId=1&environmentId=10`

Response
```json
{
  "projectTrend": [
    { "date": "2026-04-01", "projectName": "Billing", "count": 3 }
  ],
  "environmentTrend": [
    { "date": "2026-04-01", "environmentName": "DEV", "count": 5 }
  ],
  "changeRequestTrend": [
    { "date": "2026-04-01", "status": "APPROVED", "count": 2 }
  ],
  "executionTrend": [
    { "date": "2026-04-01", "result": "SUCCESS", "count": 4 }
  ]
}
```

## 6.6 변경 요청 검증

### `POST /api/change-requests/validate`

Request
```json
{
  "projectId": 1,
  "environmentId": 10,
  "title": "add table",
  "description": "create customer table",
  "changeType": "DDL",
  "sql": "create table customer (...)",
  "rollbackPlan": "drop table customer"
}
```

실패 응답
```json
{
  "valid": false,
  "fieldErrors": {
    "title": "제목을 입력해 주세요.",
    "sql": "SQL 문법이 올바르지 않습니다."
  }
}
```

## 6.7 변경 요청 제출

### `POST /api/change-requests`

정상 응답
```json
{
  "changeRequestId": 100,
  "status": "REQUESTED"
}
```

---

## 7. FE/BE 협업 시 필요한 전달 사항

## 7.1 FE 전달 사항

1. DB Environment 생성/수정 폼은 `Test Connection` 비동기 호출을 지원해야 한다.
2. Create/Update 시 서버가 중복 오류를 필드별로 내려주면 FE는 해당 필드 하단에 매핑해야 한다.
3. 변경 요청 검증 실패는 글로벌 alert가 아니라 inline field error로 렌더링해야 한다.
4. Dashboard는 Chart.js line chart 기준으로 4개 데이터셋을 그릴 수 있어야 한다.

## 7.2 BE 전달 사항

1. DB Connection Test는 저장 전 임시 입력값으로 수행 가능한 API를 제공해야 한다.
2. DB Environment 생성/수정 시 중복 검증은 서버에서 최종 강제해야 한다.
3. 삭제는 `USE_YN='N'` 로 처리하고 기본 목록에서 제외해야 한다.
4. Validation 응답은 fieldErrors 구조를 지원해야 한다.
5. Dashboard 응답은 선 그래프에 바로 바인딩 가능한 시계열 포맷으로 제공해야 한다.

## 7.3 공통 합의 포인트

| 항목 | 합의안 |
|---|---|
| 중복 기준 | DB Type + Host + Port + DB Name |
| Test Connection 시점 | 수동 버튼 클릭, Create 직전, Update 직전 |
| 삭제 기준 | 논리 삭제, 물리 삭제 아님 |
| Dashboard 기본 기간 | 최근 30일 |
| 변경 요청 검증 메시지 | 필드별 inline 표시 |

---

## 8. 데이터 정책 반영

## 8.1 USE_YN 논리 삭제
- Project, DbEnvironment, Permission, ChangeRequest 공통 적용
- 기본 조회 조건: `USE_YN='Y'`

## 8.2 중복 검증 기준 컬럼
- `db_type`
- `host`
- `port`
- `db_name`

권장 DB 제약:
- 활성/비활성 포함 유니크 정책은 애플리케이션 검증 기준으로 우선 정의
- 운영 안정성을 위해 DB unique index는 별도 검토

## 8.3 Dashboard 집계 기준 데이터

| 지표 | 원천 데이터 |
|---|---|
| 프로젝트별 현황 | change_request.created_at |
| DB 환경별 현황 | connection_test_history.created_at 또는 execution_history |
| 변경 요청 현황 | change_request.status, created_at, approved_at, rejected_at |
| 실행 이력 현황 | execution_history.result, executed_at |

---

## 9. 최종 정리

본 업데이트 문서는 다음 5가지를 명확히 정의한다.

1. 중복 DB Environment 판단 기준  
   - `DB Type + Host + Port + DB Name`

2. Test Connection 실행 시점과 결과 표시 방식  
   - 수동 버튼 클릭, Create 직전, Update 직전  
   - 버튼 하단/결과 영역에 성공/실패 메시지 명확히 표시

3. 삭제 후 리스트 노출 정책  
   - `USE_YN='N'` 논리 삭제  
   - 기본 리스트 미노출  
   - 실제 DB 삭제 아님

4. Dashboard 선 그래프의 X축/Y축 및 집계 기준  
   - X축: 날짜  
   - Y축: 건수  
   - 프로젝트/환경/변경 요청/실행 이력별 시계열 집계

5. 변경 요청 등록 화면의 필드별 에러 메시지 정책  
   - 모든 오류는 inline field error  
   - SQL 오류는 SQL 영역 하단  
   - 서버 검증 결과도 동일 위치에 매핑

