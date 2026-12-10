<div align="center">

<img src="docs/images/tikit-logo.png" width="260" alt="TIKIT" />

### 대기열 기반 입장 제어와 좌석 동시성 관리를 적용한 공연 티켓 예매 서비스

공연 탐색부터 예매, 결제, 사후 관리까지<br/>
하나의 웹 서비스에서 제공합니다.

![Java](https://img.shields.io/badge/Java%2021-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React%2019-61DAFB?style=flat-square&logo=react&logoColor=black)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-FF4438?style=flat-square&logo=redis&logoColor=white)
![AWS](https://img.shields.io/badge/AWS%20EC2-FF9900?style=flat-square&logo=amazonec2&logoColor=white)

**[바로가기](#목차)**

</div>

---

## 목차

<table>
<tr><td valign="top" width="50%">

**01 · 프로젝트 소개**
- [프로젝트 개요](#프로젝트-개요)
- [기획 배경 및 목적](#기획-배경-및-목적)
- [팀 구성 및 역할](#팀-구성-및-역할)

**02 · 서비스 구성**
- [주요 기능](#주요-기능)
- [권한별 서비스 구성](#권한별-서비스-구성)
- [사용자 여정](#사용자-여정)

**03 · 기술 설계 및 구현**
- [기술 스택](#기술-스택)
- [시스템 아키텍처](#시스템-아키텍처)
- [핵심 기술 구현](#핵심-기술-구현)
- [API 명세서](#api-명세서)

</td><td valign="top" width="50%">

**04 · 개발 성과 및 검증**
- [성능 테스트](#성능-테스트)
- [CI/CD 및 배포](#cicd-및-배포)

**05 · 실행 및 개발 규칙**
- [실행 방법](#실행-방법)
- [개발 규칙](#개발-규칙)

**06 · 향후 발전 방향**
- [한계점 및 개선 방향](#한계점-및-개선-방향)

</td></tr>
</table>

---

## 프로젝트 개요

티켓 예매는 평소에 한산하다가 **예매 오픈 순간에만 모든 트래픽이 몰립니다.** 
TIKIT은 그 순간을 견디는 데 초점을 맞춘 공연 티켓 예매 서비스입니다. 
**대기열**로 입장 순서를 제어하고, **Redis 기반 좌석 선점**으로 중복 판매를 막고, **멱등성 처리**로 같은 요청이 두 번 들어와도 결과가 하나가 되도록 설계했습니다.

공연 정보는 **KOPIS 공연예술통합전산망 API**로 불러오며, 매니저가 직접 등록할 수도 있습니다.

| 항목 | 내용 |
| --- | --- |
| 프로젝트명 | TIKIT — 공연 티켓 예매 서비스 |
| 개발 기간 | 2026.10.15 ~ 2026.12.10 (8주) |
| 개발 인원 | 초기 6명 · 최종 5명 |
| 소속 | [현대이지웰] Java 풀스택 개발자 아카데미 최종 프로젝트 · 1조 |
| 개발 목표 | 공연 등록부터 예매·결제·사후 관리까지 구현 |
| 서비스 URL | http://16.209.15.83 |
| API 명세서 | [Notion 문서](https://daisy-month-d08.notion.site/API-820334b4252683f9bd9581b6cbb5354f) |

---

## 기획 배경 및 목적

기존 티켓 예매 서비스를 살펴보며 네 가지 문제를 정리하고, 각각에 대응하는 목표를 세웠습니다.

| 기획 배경 | 개발 목적 |
| --- | --- |
| **동시 접속 요청 집중**<br/>예매 시작 시 다수의 사용자가 동시 접속 | **동시 접속 관리**<br/>대기열을 통한 예매 요청 관리 |
| **예매 데이터 정합성**<br/>좌석 중복 예매 및 결제 오류 방지 필요 | **안정적인 예매**<br/>좌석 선점 및 결제 상태 관리 |
| **사용자 이용 편의성**<br/>공연 탐색부터 예매 관리까지의 이용 흐름 | **사용자 중심 서비스**<br/>일관된 공연 탐색 및 예매 환경 제공 |
| **공연 서비스 운영**<br/>공연 등록·게시 및 예매 관리의 필요성 | **통합 서비스 구현**<br/>공연 등록부터 예매 및 운영 관리까지 구현 |

---

## 팀 구성 및 역할

<table> 
<thead> 
<tr>
<th width="80">구분</th>
<th width="90">이름</th> 
<th width="240">담당 영역</th> 
<th>주요 개발 업무</th> 
</tr> 
</thead> 
<tbody> 
<tr>
<td align="center">팀장</td> 
<td align="center"><b>이사랑</b></td>
<td>회원정보 · 마이페이지 · 알림 · 인증 및 서버 배포</td>
<td> - 회원정보 조회·수정, 비밀번호 변경, 회원 탈퇴 및 마이페이지<br/>
- 공연별 예매 시작 알림 신청·해제, 전체 수신 설정 및 사이트 내부 알림<br/> 
- JWT 인증 및 인가, 서버 환경 구축·배포 및 운영 관리 
</td>
</tr>
<tr> 
<td align="center">팀원</td>
<td align="center"><b>김기현</b></td> 
<td>공연 조회 · 검색 및 관심 공연 관리</td>
<td> - 공연 목록·상세·회차 조회 및 검색·페이징<br/> 
- 관심 공연 등록·해제 및 멱등성 처리<br/>
- 예매 시작 알림 연동, 인증 가드 및 API 검증
</td>
</tr>
<tr> 
<td align="center">팀원</td>
<td align="center"><b>박은진</b></td> 
<td>공연 등록 · 게시 및 판매 관리</td> 
<td> - 공연 등록·수정·게시 및 판매 중지 구현<br/>
- KOPIS API 기반 공연 정보 조회 및 등록<br/> 
- 공연 회차·좌석 템플릿·등급별 가격 및 판매 기간 설정 페이지 구현 
</td> 
</tr>
<tr> 
<td align="center">팀원</td> 
<td align="center"><b>양우혁</b></td>
<td>관리자 기능 및 RAG 챗봇</td> 
<td> - 회원 상태·MANAGER 계정 및 권한 관리<br/> 
- 정책 문서 등록·분할·임베딩 및 PostgreSQL 벡터 저장<br/>
- 관련 정책 검색·근거 기반 답변 생성 및 챗봇 화면 연동 
</td>
</tr> 
<tr> <td align="center">팀원</td>
<td align="center"><b>최정환</b>
</td> <td>예매 및 결제 · 환불</td> 
<td> - 토스페이먼츠 결제 승인·예매 확정·전체 취소 및 환불<br/>
- 중복 결제 방지(멱등키) 및 트랜잭션 관리, 결제 결과 자동 복구 
</td>
</tr>
<tr> <td align="center">전 팀장</td>
<td align="center"><b>김민성</b></td>
<td>인증 · 인가 및 대기열 · 예매 시스템</td> 
<td> - 회원가입·로그인·로그아웃 및 JWT 인증·인가 구현<br/>
- 대기열·입장 제어 및 예매 권한 관리<br/>
- 좌석 중복 선점 방지·임시 예매·만료 처리 및 예매 상태 관리 
</td> </tr> </tbody> </table>
---

## 주요 기능

| 영역 | 기능 |
| --- | --- |
| **공연 탐색** | 장르, 공연장, 기간 복합 검색과 페이징 |
| **공연 예매** | 대기열 진입 → 좌석 선택 → 임시 예매 |
| **결제 및 환불** | Toss Payments 연동, 전액 취소 및 환불 |
| **마이페이지** | 예매 내역, 취소, 회원 정보, 예매 오픈 알림 |
| **AI 챗봇** | RAG 기반 예매·취소·환불 문의 응답 |
| **운영 관리** | 공연 등록 및 게시, 계정 권한 관리 |

### 권한별 서비스 구성

사용자 역할에 따라 서비스 기능과 운영 권한을 분리했습니다.

| MEMBER<br/>일반 사용자 | MANAGER<br/>매니저 | ADMIN<br/>관리자 |
| --- | --- | --- |
| 공연 탐색 및 상세 조회 | 공연 등록 및 게시 | 매니저 계정 관리 |
| 좌석 선택 및 예매·결제 | 공연 회차 설정 | 권한 및 사용자 관리 |
| 예매 취소 및 마이페이지 | 좌석 및 가격 설정 | 서비스 관리 기능 |
| 예매 시작 알림 | KOPIS 공연 정보 연동 | |
| AI 챗봇 이용 | | |

---

## 사용자 여정

```
STEP 1          STEP 2         STEP 3         STEP 4
회원가입·로그인 → 공연 탐색   → 대기열 진입  → 좌석 선택
계정 생성·인증    목록·상세 조회   순번·입장 권한   회차 및 좌석 선택

STEP 5          STEP 6         STEP 7         STEP 8
임시 예매     →  결제        → 예매 확정    → 마이페이지
좌석 선점·만료    토스페이먼츠     좌석 판매·티켓 발급  예매 내역·취소
```

---

## 기술 스택

| 영역 | 기술 |
| --- | --- |
| **Frontend** | ![React](https://img.shields.io/badge/React%2019-61DAFB?style=flat-square&logo=react&logoColor=black) ![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=flat-square&logo=typescript&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-646CFF?style=flat-square&logo=vite&logoColor=white) ![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-06B6D4?style=flat-square&logo=tailwindcss&logoColor=white) ![TanStack Query](https://img.shields.io/badge/TanStack%20Query-FF4154?style=flat-square&logo=reactquery&logoColor=white) ![Zustand](https://img.shields.io/badge/Zustand-443E38?style=flat-square) |
| **Backend** | ![Java](https://img.shields.io/badge/Java%2021-ED8B00?style=flat-square&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot%204.1-6DB33F?style=flat-square&logo=springboot&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white) ![JPA](https://img.shields.io/badge/Spring%20Data%20JPA-6DB33F?style=flat-square&logo=spring&logoColor=white) ![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat-square&logo=gradle&logoColor=white) ![JWT](https://img.shields.io/badge/JWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white) |
| **Data** | ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white) ![pgvector](https://img.shields.io/badge/pgvector-4169E1?style=flat-square) ![Redis](https://img.shields.io/badge/Redis-FF4438?style=flat-square&logo=redis&logoColor=white) ![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=flat-square&logo=flyway&logoColor=white) |
| **External API · AI** | ![KOPIS](https://img.shields.io/badge/KOPIS%20API-E8392E?style=flat-square) ![Toss Payments](https://img.shields.io/badge/Toss%20Payments-0064FF?style=flat-square) ![Ollama](https://img.shields.io/badge/Ollama-000000?style=flat-square&logo=ollama&logoColor=white) |
| **Infra · CI/CD** | ![AWS EC2](https://img.shields.io/badge/AWS%20EC2-FF9900?style=flat-square&logo=amazonec2&logoColor=white) ![Nginx](https://img.shields.io/badge/Nginx-009639?style=flat-square&logo=nginx&logoColor=white) ![systemd](https://img.shields.io/badge/systemd-000000?style=flat-square) ![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-2088FF?style=flat-square&logo=githubactions&logoColor=white) |
| **테스트 · 성능** | ![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=flat-square&logo=junit5&logoColor=white) ![k6](https://img.shields.io/badge/k6-7D64FF?style=flat-square&logo=k6&logoColor=white) |
| **문서화 · 협업** | ![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=flat-square&logo=swagger&logoColor=black) ![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white) |
| **개발 환경** | ![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ%20IDEA-000000?style=flat-square&logo=intellijidea&logoColor=white) ![DataGrip](https://img.shields.io/badge/DataGrip-000000?style=flat-square&logo=datagrip&logoColor=white) |

---

## 시스템 아키텍처

![시스템 아키텍처](docs/images/system-architecture.png)

애플리케이션은 **AWS EC2(Ubuntu)** 한 대에서 동작합니다. Nginx가 단일 진입점이 되어 화면 요청은 React 정적 파일로, API 요청은 Spring Boot로 넘깁니다. RAG 임베딩과 답변 생성만 별도 호스트의 Ollama 서버에서 처리합니다.

---

## 핵심 기술 구현

### 01. 좌석 동시 선점 제어

좌석마다 Redis에 잠금을 걸어 **먼저 잡은 요청만** 선점에 성공합니다.

- 데이터베이스 잠금을 쓰지 않아 사용자가 늘어도 DB 부하가 거의 증가하지 않습니다
- 선점에는 만료 시간이 있어, 결제하지 않고 이탈해도 좌석이 자동으로 풀립니다
- **100명이 같은 좌석을 동시에 요청해도 성공은 정확히 1건** ([성능 테스트](#성능-테스트))

### 02. 대기열 기반 입장 제어

예매 오픈 시 모든 요청이 한꺼번에 들어오지 않도록 입장 순서를 제어합니다.

- 입장 자격을 받은 사용자만 좌석 선점 API에 접근할 수 있습니다
- 입장권 없이 좌석을 요청하면 거절됩니다

### 03. 멱등성 처리

네트워크가 끊기거나 사용자가 버튼을 두 번 눌러도 결과가 하나여야 하는 요청에 적용했습니다.

- 요청 본문을 **SHA-256으로 해시**해, 같은 키에 다른 내용이 오면 거부합니다
- 처리 상태를 `PROCESSING` → `SUCCEEDED` / `FAILED` 로 기록해 진행 중 재요청도 구분합니다
- `(member_id, operation_id, idempotency_key)` 유니크 제약으로 중복 처리를 막습니다
- 공연 게시, 결제, 관심 공연 등록 등 **두 번 실행되면 안 되는 동작**에 적용했습니다

### 04. 계정 권한 및 3단계 접근 제어

요청 하나가 **세 곳**을 지납니다.

| 단계 | 보는 것 | 막히면 |
| --- | --- | --- |
| `SecurityConfig` | 주소. 관리자 주소는 ADMIN만, 대기열·좌석은 MEMBER만 | `403` |
| `JWTCheckFilter` | 토큰 위조·만료, **DB에서 회원을 다시 찾아** 상태 확인 | `401` |
| `PerformanceAccessChecker` | DB의 역할, 공연 소유자, 현재 계정 상태 | `403` |

**토큰만 믿지 않고, 중요한 동작은 매 요청마다 데이터베이스를 다시 확인합니다.** 토큰은 발급된 순간에 멈춰 있지만 권한과 계정 상태는 그 뒤에도 바뀌기 때문입니다.

역할과 상태는 **따로** 둡니다. 정지된 매니저도 역할은 여전히 매니저지만, 아무것도 할 수 없어야 하기 때문입니다.

| | 역할 (ROLE) | 상태 (STATUS) |
| --- | --- | --- |
| 묻는 것 | 무엇을 할 수 있는 사람인가 | 지금 할 수 있는 상태인가 |
| 값 | `MEMBER` · `MANAGER` · `ADMIN` | `ACTIVE` · `SUSPENDED` · `WITHDRAWN` |

### 05. RAG 기반 문의 응답

정책 문서를 임베딩해 **근거가 있는 답변**만 생성합니다.

- 정책 문서를 분할·임베딩해 **PostgreSQL(pgvector)** 에 저장합니다
- 질문과 유사한 정책을 검색한 뒤, 그 내용을 근거로 답변을 만듭니다
- 임베딩과 답변 생성은 **별도 호스트의 Ollama 서버**에서 처리합니다

---

## 성능 테스트

좌석 하나를 여러 명이 **같은 순간에** 눌렀을 때 중복 선점이 생기는지 검증했습니다.

| 항목 | 내용 |
| --- | --- |
| 도구 | k6 |
| 대상 API | `PUT /api/v1/sessions/{sessionId}/seats/{seatId}/hold` |
| 방식 | 전원이 같은 시각까지 대기했다가 동시 요청 |
| 통과 기준 | 선점 성공 **정확히 1건** |

### 결과

| | 30명 | 100명 |
| --- | --- | --- |
| **선점 성공 (204)** | **1** | **1** |
| 이미 선점 (409) | 29 | 99 |
| 예상 밖 응답 | 0 | 0 |
| 응답 시간 평균 | 417.1 ms | 426.5 ms |
| 응답 시간 p95 | 615.7 ms | 734.6 ms |
| 응답 시간 최대 | 797.2 ms | 753.0 ms |

사용자가 **3배로 늘었는데 평균 응답은 9밀리초밖에 늘지 않았습니다.** 좌석 경쟁을 Redis에서 처리해 데이터베이스 접근이 증가하지 않기 때문입니다.

> 응답 시간은 개발 설정에서 측정한 값입니다. SQL 로그를 전부 출력하는 상태라 운영 환경에서는 더 빠릅니다.

---

## API 명세서

전체 명세는 **[Notion 문서](https://daisy-month-d08.notion.site/API-820334b4252683f9bd9581b6cbb5354f)** 에 정리되어 있습니다.

서버 실행 후 **Swagger UI**에서도 확인할 수 있습니다.

```
http://localhost:8080/swagger-ui/index.html
```

주요 엔드포인트는 역할별로 주소가 나뉩니다.

| 역할 | 주소 | 예시 |
| --- | --- | --- |
| MEMBER | `/api/v1/sessions`, `/api/v1/bookings`, `/api/v1/me` | `PUT /api/v1/sessions/{id}/seats/{id}/hold` |
| MANAGER | `/api/v1/manager/**` | `POST /api/v1/manager/performances` |
| ADMIN | `/api/v1/admin/**` | `PATCH /api/v1/admin/members/{id}/role` |

---

## CI/CD 및 배포

![배포 파이프라인](docs/images/deployment.png)

| 워크플로 | 트리거 | 하는 일 |
| --- | --- | --- |
| `TIKIT CI` | PR 생성, `dev`·`main` push | 컴파일, 테스트 |
| `TIKIT CD` | `dev` push | CI 통과 후 SSH로 EC2에 배포 |

- **CI가 실패하면 배포는 시작되지 않습니다.** 깨진 코드가 서버에 올라가지 않도록 막습니다
- 동시에 두 번 배포되지 않도록 순서대로 처리합니다
- `dev` 가 배포 브랜치입니다. 머지되는 순간 운영 서버에 반영됩니다
- 애플리케이션은 EC2에서 **systemd** 로 관리됩니다

---

## 실행 방법

### 사전 준비

JDK 21 · Node.js 20+ · PostgreSQL · Redis

### 설정 파일

민감한 값은 저장소에 두지 않습니다. `backend/src/main/resources/secrets.properties` 를 직접 만들어야 합니다.

```properties
DB_HOST=
DB_PORT=5432
LOCAL_DB_NAME=
LOCAL_DB_USERNAME=
LOCAL_DB_PASSWORD=
LOCAL_REDIS_DATABASE=

REDIS_HOST=
REDIS_PORT=
REDIS_PASSWORD=

JWT_SECRET=
KOPIS_SERVICE_KEY=
TOSS_CLIENT_KEY=
TOSS_SECRET_KEY=
```

> 실제 값은 팀 내부 채널로만 공유합니다. **저장소에 커밋하지 마세요.**

### 백엔드

```bash
cd backend
./gradlew bootRun --args='--spring.profiles.active=local'
```

데이터베이스 스키마는 **Flyway가 기동 시 자동 적용**합니다.

### 프론트엔드

```bash
cd frontend
npm install
npm run dev
```

### 테스트

```bash
cd backend
./gradlew test          # 단위·통합 테스트
./gradlew localDbTest   # PostgreSQL 연동 테스트
```

---

## 개발 규칙

### 브랜치

`dev` 가 기준이자 배포 브랜치입니다. `dev` 에서 분기해 PR로 올립니다.

```
feat/123-공연-등록      기능 추가
fix/456-토큰-만료       버그 수정
chore/789-의존성-정리   설정·잡무
```

### 데이터베이스 변경

Flyway를 쓰므로 **이미 적용된 마이그레이션 파일은 수정하지 않습니다.** 새 버전 파일을 추가하세요.

```
V7__add_credentials_version.sql    ← 이미 적용됨, 건드리지 않음
V8__새_변경_내용.sql                ← 새로 추가
```

### 보안

- 비밀번호, API 키, 인증서는 `secrets.properties` 에만 두고 저장소에 올리지 않습니다
- 추적되는 설정 파일에는 `${ENV_NAME}` 형태의 플레이스홀더만 씁니다
- 업로드 파일(`uploads/`)은 커밋 대상이 아닙니다

---

## 한계점 및 개선 방향

| 한계 | 개선 방향 |
| --- | --- |
| 역할·상태를 변경해도 이미 발급된 토큰은 만료까지 유효합니다. 실제 동작은 서비스 계층에서 DB를 다시 확인하므로 막히지만, 토큰 자체는 살아 있습니다 | 역할·상태 변경 시에도 `credentialsVersion` 을 증가시키고 리프레시 토큰을 삭제 |
| 권한 검사를 서비스 메서드마다 직접 호출합니다. 새 기능에서 누락하면 검사 없이 통과합니다 | 어노테이션과 AOP로 전환해 누락이 드러나도록 |
| 직접 등록한 공연 이미지를 서버 디스크에 저장합니다. 서버를 늘릴 수 없고, 안 쓰는 파일이 쌓이며, 파일이 사라지면 복구할 수 없습니다 | S3로 분리하고, 어떤 공연도 가리키지 않는 파일을 주기적으로 정리 |
| 멱등 기록에 만료 시각은 있으나 삭제 작업이 없어 테이블이 계속 증가합니다 | 기존 배치 스케줄러에 만료 기록 삭제 추가 |
| 공연 삭제 기능이 없습니다. 예매 내역이 공연을 참조하므로 의도적으로 제외했으나, 작성 중인 공연도 삭제할 수 없습니다 | 게시 이력과 예매가 없는 공연에 한해 삭제 허용 |
| 부하 테스트가 좌석 선점 한 지점, 로컬 환경에 한정됩니다 | 운영 환경에서 예매 전 구간을 시나리오로 묶어 측정 |