<div align="center">

# Career Catcher (캐리어캐처)

이력서와 채용공고를 양방향으로 이어 주는 AI 매칭 서비스

LG CNS AM Inspire Camp 7기 미니프로젝트 5조 (6명 · 12/15 ~ 12/21)

</div>

## 팀원

| 이름   | GitHub                                           | 역할             | 담당 기능                                                                                         |
| ------ | ------------------------------------------------ | ---------------- | ------------------------------------------------------------------------------------------------- |
| 김지윤 | [@jiyun1006](https://github.com/jiyun1006)       | 팀장 · 공통 설정 | 회원가입·로그인(JWT), 역할 구분, 채용담당자 지원자 관리(목록·합격/불합격), 공통 레이아웃·사이드바 |
| 이도경 | [@didrodldk](https://github.com/didrodldk)       | BE · FE          | 이력서 등록·수정·공개 설정, 마이페이지, 공고 지원·취소·내 지원 내역, 지원자 이력서 상세 보기      |
| 신예진 | [@angella4724](https://github.com/angella4724)   | BE · FE          | 채용공고 등록·수정·삭제, 내 공고 목록, 공고 상세(지원자 수·소유자 버튼), 시드 공고                |
| 백지원 | [@jiwon-lab](https://github.com/jiwon-lab)       | BE · FE · AI     | 공고 RAG, 이력서·공고 매칭 점수, 맞춤 공고 추천                                                   |
| 김영섭 | [@yskim6559](https://github.com/yskim6559)       | BE · FE · AI     | AI 채용 도우미(챗봇), 이력서·지원 조회 Tool, 인재 추천                                            |
| 함세현 | [@tpgusfpwjsem](https://github.com/tpgusfpwjsem) | BE · FE          | 공고 조건 검색(기술·경력·지역)·페이징, 채용담당자 이력서 검색                                     |

> 1인 1기능 원칙, 각자 맡은 기능의 BE·FE를 함께 개발합니다.

## 서비스 소개

구직자는 이력서를 등록하면 나에게 맞는 채용공고를 추천받고, 채용담당자는 공고를 등록하면 잘 맞는 인재를 추천받는 양방향 매칭 서비스입니다.

| 사용자     | 할 수 있는 일                                                                        |
| ---------- | ------------------------------------------------------------------------------------ |
| 구직자     | 이력서 등록 → 공고 검색 → AI 채용 도우미로 맞춤 공고 추천 → 지원 → 지원 결과 확인    |
| 채용담당자 | 공고 등록 → 지원자 관리 (서류합격/불합격) → 이력서 검색 → AI 채용 도우미로 인재 추천 |

| 기능           | 설명                                                                                            |
| -------------- | ----------------------------------------------------------------------------------------------- |
| 인증           | 회원가입·로그인 (JWT), 구직자/채용담당자 역할 구분                                              |
| 이력서 관리    | 이력서 등록·수정, 공개 여부 설정 (구직자)                                                       |
| 채용공고 관리  | 채용공고 등록·수정·삭제, 내 공고 목록 (채용담당자)                                              |
| 지원 관리      | 공고 지원·취소, 내 지원 내역, 전체 지원자 목록·상태 변경, 지원자 이력서 상세                    |
| 목록·검색      | 공고 조건 검색(기술·경력·지역) + 페이징, 이력서 검색(채용담당자 전용)                           |
| AI 채용 도우미 | RAG로 채용공고 질의응답·맞춤 공고 추천, Tool로 내 이력서·지원 정보 조회, 채용담당자는 인재 추천 |

## 산출물 문서

| 번호 | 문서                                                     |
| ---- | -------------------------------------------------------- |
| 1    | [프로젝트 계획서](docs/1.프로젝트계획서.md)              |
| 2    | [시스템 아키텍처 설계서](docs/2.시스템아키텍쳐설계서.md) |
| 3    | [데이터베이스 설계서](docs/3.%20데이터베이스설계서.md)   |
| 4    | [API 설계서](docs/4.API설계서.md)                        |
| 5    | [Backend 개발 명세서](docs/5.Backend개발명세서.md)       |
| 6    | [Frontend 개발 명세서](docs/6.Frontend개발명세서.md)     |
| 7    | [AI 모듈 연동 명세서](docs/7.AI모듈연동명세서.md)        |

## 기술 스택

| 구분     | 사용 기술                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Backend  | ![Spring Boot](https://img.shields.io/badge/Spring_Boot_4.0-6DB33F?style=flat-square&logo=springboot&logoColor=white) ![Java](https://img.shields.io/badge/Java_17-007396?style=flat-square&logo=openjdk&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white) ![JWT](https://img.shields.io/badge/jjwt_0.12.7-000000?style=flat-square&logo=jsonwebtokens&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white) |
| AI       | ![Spring AI](https://img.shields.io/badge/Spring_AI_2.0.3-6DB33F?style=flat-square&logo=spring&logoColor=white) ![OpenAI](https://img.shields.io/badge/gpt--4o--mini-412991?style=flat-square&logo=openai&logoColor=white) ![Embedding](https://img.shields.io/badge/text--embedding--3--small-412991?style=flat-square&logo=openai&logoColor=white)                                                                                                                                                                                                                        |
| DB       | ![MariaDB](https://img.shields.io/badge/MariaDB-003545?style=flat-square&logo=mariadb&logoColor=white) ![PGvector](https://img.shields.io/badge/PostgreSQL_PGvector-4169E1?style=flat-square&logo=postgresql&logoColor=white)                                                                                                                                                                                                                                                                                                                                               |
| Frontend | ![Next.js](https://img.shields.io/badge/Next.js_16-000000?style=flat-square&logo=nextdotjs&logoColor=white) ![React](https://img.shields.io/badge/React_19-61DAFB?style=flat-square&logo=react&logoColor=black) ![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=flat-square&logo=typescript&logoColor=white) ![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS_4-06B6D4?style=flat-square&logo=tailwindcss&logoColor=white) ![shadcn/ui](https://img.shields.io/badge/shadcn%2Fui-000000?style=flat-square&logo=shadcnui&logoColor=white)        |
| 협업     | ![oxlint](https://img.shields.io/badge/oxlint-1F2937?style=flat-square) ![oxfmt](https://img.shields.io/badge/oxfmt-1F2937?style=flat-square) ![Husky](https://img.shields.io/badge/husky_+_lint--staged-000000?style=flat-square) ![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white)                                                                                                                                                                                                                                      |

## 시작하기

### 사전 준비

- JDK 17, Node.js (LTS), IntelliJ IDEA, VS Code, **Docker Desktop**
- DB(MariaDB, PGvector)는 Docker Compose로 실행하므로 따로 설치하지 않습니다.

```bash
git clone https://github.com/lgcns-mjp1-team/mjp1.git
cd mjp1
```

### DB 실행 (Docker)

> ⚠️ **로컬에 설치된 MariaDB 서비스를 먼저 꺼 주세요.** 켜져 있으면 3306 포트가 겹쳐서 `Access denied for user ...@'localhost'` 에러가 납니다.
>
> - Windows (관리자 PowerShell): `Stop-Service MariaDB` / 자동 시작 끄기: `Set-Service MariaDB -StartupType Manual`
> - Windows (관리자 Git Bash): `net stop MariaDB`
> - Mac (Homebrew): `brew services stop mariadb`
> - 수업용 `rag-pgvector` 컨테이너가 떠 있다면 `docker stop rag-pgvector`

1. `backend/.env.example`을 복사해 `backend/.env` 생성 → 값은 팀 채팅방 공지 참고
2. Docker Desktop 실행 후

```bash
cd backend
docker compose up -d      # MariaDB(3306/appdb) + PGvector(5432/vectordb) 실행
docker compose ps         # 두 컨테이너 모두 Up 확인
```

| 명령                          | 설명                                                            |
| ----------------------------- | --------------------------------------------------------------- |
| `docker compose down`         | 컨테이너 종료 (데이터 유지)                                     |
| `docker compose down -v`      | 볼륨까지 삭제 (데이터·계정 초기화, `.env` 비밀번호 변경 시에만) |
| `docker compose logs mariadb` | 로그 확인                                                       |

### Backend (`:8080`)

1. IntelliJ에서 `backend/` 폴더 열기
2. `BackendApplication` 실행 (`backend/.env`를 자동으로 읽음)
3. 로그에 `Started BackendApplication`이 나오면 DB 연결 성공

```bash
# 터미널 실행 시
cd backend
./mvnw spring-boot:run
```

PGvector 확인: `docker compose exec pgvector psql -U <PGVECTOR_USERNAME> -d vectordb -c "\dt"` → `vector_store` 테이블이 보이면 정상

### Frontend (`:3000`)

```bash
cd frontend
npm install                 # husky 커밋 검사 자동 설정 (백엔드만 작업해도 1번은 필수)
cp .env.example .env.local
npm run dev
```

- VS Code 추천 확장 알림이 뜨면 Install 해 주세요.
- 커밋 시 lint-staged로 검사합니다.

### 환경변수

**Backend** (`backend/.env.example` → `backend/.env`로 복사)

| 키                                        | 설명                                                             |
| ----------------------------------------- | ---------------------------------------------------------------- |
| `MARIADB_URL`                             | MariaDB 접속 주소 (`jdbc:mariadb://localhost:3306/appdb`)        |
| `MARIADB_USERNAME` / `MARIADB_PASSWORD`   | MariaDB 계정                                                     |
| `MARIADB_ROOT_PASSWORD`                   | MariaDB 컨테이너 root 비밀번호 (Docker용)                        |
| `PGVECTOR_URL`                            | PGvector 접속 주소 (`jdbc:postgresql://localhost:5432/vectordb`) |
| `PGVECTOR_USERNAME` / `PGVECTOR_PASSWORD` | PGvector 계정                                                    |
| `OPENAI_API_KEY`                          | OpenAI API 키 (**백엔드에서만 사용, 프론트 노출 금지**)          |
| `JWT_SECRET`                              | JWT 서명용 비밀 값                                               |

**Frontend** (`frontend/.env.example` → `.env.local`로 복사)

| 키                    | 설명                                      |
| --------------------- | ----------------------------------------- |
| `NEXT_PUBLIC_API_URL` | 백엔드 API 주소 (`http://localhost:8080`) |

> `.env.example`만 커밋하고 `.env`, `.env.local`은 올리지 않습니다. 실제 값은 팀 채팅방 공지를 참고하세요 (`OPENAI_API_KEY`는 각자 발급). API 키는 AI 도구·공개 채널에 붙여 넣지 마세요.

## 서비스 구조

```
[브라우저 :3000]  Next.js
      │  REST (Authorization: Bearer <JWT>)
      ▼
[Spring Boot :8080]
  ├─ Security + JWT 필터 ── 인증·인가, 소유자 검증
  ├─ 업무 API (Controller → Service → Repository) ── JPA ──▶ [MariaDB :3306 appdb]
  └─ ai/ 패키지 (Spring AI)
       ├─ Chat    ── gpt-4o-mini
       ├─ RAG     ── 임베딩(text-embedding-3-small) ──▶ [PGvector :5432 vectordb]
       └─ Tool    ── @Tool로 업무 데이터 조회 (SecurityContext로 사용자 확인)
```

- Spring AI는 별도 서버가 아니라 Backend 안의 라이브러리 (`ai/` 패키지)
- RDB(MariaDB)와 Vector DB(PGvector) 분리
- 프론트엔드는 LLM 직접 호출 금지 → 모든 AI 요청은 백엔드 경유
- LLM에는 이름·연락처 같은 개인정보를 보내지 않습니다.

### 데이터 모델

| 엔티티      | 설명                        | 주요 필드                                               |
| ----------- | --------------------------- | ------------------------------------------------------- |
| Member      | 회원 (구직자/채용담당자)    | email, password, name, role                             |
| Resume      | 이력서 (회원 1:1)           | member, title, skills, careerYears, isPublic            |
| JobPosting  | 채용공고 (채용담당자 N:1)   | recruiter, companyName, title, requiredSkills, deadline |
| Application | 지원 (이력서 N:1, 공고 N:1) | resume, jobPosting, status                              |

> 상세 필드는 [데이터베이스 설계서](docs/3.%20데이터베이스설계서.md) 참고.

## 폴더 구조

```
mjp1/
├── backend/                    ← Spring Boot (Maven)
│   ├── .env.example
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/mjp1team/mjp1/
│       │   ├── BackendApplication.java
│       │   ├── controller/ service/ repository/ entity/ dto/ exception/ security/ config/
│       │   └── ai/             ← Spring AI (Chat, RAG, Tool)
│       └── resources/
│           ├── application.properties
│           └── prompts/        ← 프롬프트 템플릿 (.st)
├── frontend/                   ← Next.js (App Router, src/)
│   ├── .env.example
│   └── src/                    ← app(페이지), components, lib, stores
├── docs/                       ← 산출물 문서 7종
└── README.md
```

## 브랜치 전략

```
main                ← 기본·발표용 브랜치 (직접 push 금지, PR로만 머지)
 ├ feature/login    ← 기능 작업은 feature/기능명
 ├ feature/chatbot
 └ feature/readme
```

- 작업 시작 전 항상 **최신 main**에서 브랜치 생성
- 작업 중 main이 바뀌면 `git pull origin main`으로 반영해 주세요.

```bash
git checkout main
git pull
git checkout -b feature/login
# 작업 후
git push -u origin feature/login
```

## 코드 컨벤션

### 백엔드 패키지 구조

`backend/src/main/java/com/mjp1team/mjp1/` 아래에 **레이어별**로 둡니다. 기능별 폴더(`search/`, `resume/` 등)로 나누지 않습니다.

```
com.mjp1team.mjp1
├─ controller/   REST API (하위 폴더 없이 바로)
├─ service/      비즈니스 로직
├─ repository/   JPA Repository
├─ entity/       JPA 엔티티
├─ dto/          요청·응답 DTO (기능별 하위 폴더)
├─ exception/    ErrorCode, BusinessException, 전역 예외 처리
├─ security/     SecurityConfig, JWT
├─ config/       CORS, DataSource 등 설정
└─ ai/           Spring AI (기능별 하위 폴더)
```

| 위치                                             | 규칙                                                                                                                                                                                  |
| ------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `controller/` `service/` `repository/` `entity/` | 하위 폴더 없이 바로. 파일명으로 구분 (`ResumeController`, `ResumeService`)                                                                                                            |
| `dto/`                                           | **`dto/기능명/`** 으로 나눔 (`dto/auth/`, `dto/member/`, `dto/resume/`, `dto/posting/`, `dto/application/`, `dto/search/`). 모두가 쓰는 공통 DTO(`ApiResponse` 등)는 `dto/` 바로 아래 |
| `ai/`                                            | `ai/rag/`, `ai/tool/`, `ai/chat/`처럼 기능별로 나누고, 그 안에서는 Controller·Service·DTO 파일을 하위 폴더 없이 같이 둠                                                               |

- **엔티티는 공용 `entity/` 하나만 사용합니다.** 담당자가 아닌 사람이 `Member`, `Resume`, `JobPosting` 등을 새로 만들지 않습니다. 필요한 엔티티가 아직 없으면 담당자에게 먼저 PR을 올려 달라고 요청해 주세요. 같은 이름의 `@Entity`가 둘이면 서버가 뜨지 않을 수 있습니다.
- 담당 엔티티: Member(김지윤), Resume(이도경), JobPosting(신예진), Application(이도경)

### DTO · 엔티티 규칙

- **DTO는 `record`로 통일합니다.** 요청·응답 모두 (`SignupRequest`, `MemberResponse` 등)
- 요청 DTO에는 `@Valid`용 검증 어노테이션(`@NotBlank`, `@Size` 등)을 붙입니다.
- 응답 DTO에는 엔티티를 그대로 내보내지 않고 `from(Entity)` 정적 메서드로 변환합니다. (password 같은 민감 필드 노출 방지)
- **엔티티는 `extends BaseTimeEntity`** 로 만들어 생성일·수정일을 자동으로 채웁니다.
- 엔티티에는 `@Setter`를 두지 않고, `@NoArgsConstructor(access = PROTECTED)`와 `@Builder`를 씁니다. 값 변경은 의미 있는 메서드로 추가합니다.
- enum 필드는 `@Enumerated(EnumType.STRING)`을 씁니다.
- Service 클래스에 `@Transactional(readOnly = true)`를 두고, 쓰기 메서드에만 `@Transactional`을 붙입니다.

### API 응답 · 예외 처리

```java
// 성공: ApiResponse로 감싸서 응답
return ResponseEntity.ok(ApiResponse.ok(response));
return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response, "등록되었습니다."));

// 실패: ErrorCode에 코드 추가 후 BusinessException을 던짐
throw new BusinessException(ErrorCode.RESUME_NOT_FOUND);
```

- 성공 응답은 `{ success, data, message }`, 실패 응답은 `{ success, error{ code, message } }` 형식으로 통일합니다.
- 새 에러는 `exception/ErrorCode`의 **본인 도메인 구역**에 추가합니다. (같은 파일을 여러 명이 고치므로 구역을 나눠 충돌을 줄입니다.)
- 도메인마다 예외 클래스를 만들지 않고 `BusinessException(ErrorCode)` 하나만 사용합니다.

### 로그인 사용자 확인

- 컨트롤러: `@AuthenticationPrincipal Long memberId`
- 서비스 · AI `@Tool`: `SecurityUtil.getCurrentMemberId()`
- **요청 바디·URL로 받은 회원 ID나 LLM이 넘긴 userId는 믿지 않습니다.** 항상 토큰에서 꺼낸 memberId를 사용합니다.
- 역할 제한은 `@PreAuthorize("hasRole('RECRUITER')")`를 씁니다.

## 작업 흐름

1. main에서 `feature/기능명` 브랜치 생성 → 작업 → push
2. main으로 **PR** 생성
3. 리뷰 후 **Create a merge commit**으로 머지 (개인 커밋 기록 유지)

## PR 양식

PR 생성 시 아래 양식을 복사해서 써 주세요.

```markdown
## 작업 내용

-

## 확인

- [ ] 백엔드 기동 확인
- [ ] 프론트 빌드 확인 (`npm run build`)
- [ ] Postman / 화면에서 동작 확인

## 참고

팀원이 pull 후 해야 할 일, 스크린샷 등 (없으면 삭제)
```

## PR 규칙

| PR                 | 리뷰      | 머지 방식                                     |
| ------------------ | --------- | --------------------------------------------- |
| `feature/*` → main | 팀원 확인 | **Create a merge commit** (squash 사용 안 함) |

- PR은 작게 나눠서 올려 주세요.
- 충돌은 PR 올린 사람이 `git pull origin main`으로 해결

## 커밋 메시지

**제목 한 줄 필수**, 본문은 "왜 이렇게 했는지" 설명이 필요할 때만 작성

```
feat: 회원가입 API 추가
```

```
feat(ai): 업무 조회 Tool 추가
```

| 타입     | 의미                          |
| -------- | ----------------------------- |
| feat     | 새 기능                       |
| feat(ai) | AI 기능 (Chat, RAG, Tool)     |
| fix      | 버그 수정                     |
| refactor | 기능 변화 없는 코드 개선      |
| docs     | 문서 수정                     |
| chore    | 설정, 패키지 등 기타          |
| style    | 코드 포맷 등 (동작 변화 없음) |
| test     | 테스트 코드                   |

- 제목은 `타입: 내용`, 50자 이내, 마침표 없이
- 커밋 단위: 한 줄로 설명되는 변경 하나 (예: API 하나 구현 + 동작 확인 후 커밋)

### 커밋 자동 검사 (husky)

`frontend/`에서 `npm install`을 한 번 하면 **레포 전체**에 Git 훅이 설치됩니다.

| 시점                       | 하는 일                                             |
| -------------------------- | --------------------------------------------------- |
| 커밋 직전 (`pre-commit`)   | 스테이징된 프론트 파일에 lint-staged 검사·포맷 적용 |
| 커밋 메시지 (`commit-msg`) | 형식이 틀리면 커밋 거부                             |

```
✅ feat: 로그인 API 추가
✅ feat(ai): RAG 질의응답 추가
❌ 로그인 추가            (타입 없음)
❌ feat:로그인 추가       (콜론 뒤 공백 없음)
❌ Feat: 로그인 추가      (대문자)
```

> Mac에서 훅이 실행되지 않으면 `frontend/`에서 `chmod +x .husky/*`

## 팀 규칙

- **공통 파일은 담당자 1명만 수정** → 변경이 필요하면 담당자에게 요청해 주세요.

  | 파일                     | 담당자 |
  | ------------------------ | ------ |
  | `SecurityConfig`         | 김지윤 |
  | `DataSourceConfig`       | 김지윤 |
  | `application.properties` | 김지윤 |
  | `pom.xml`                | 김지윤 |
  | `frontend/package.json`  | 김지윤 |

- **비밀 값은 환경변수로만** 관리, 코드·커밋에 포함 금지
- **프롬프트는 `.st` 파일로 분리**, 빈 입력·긴 입력은 LLM 호출 전 400 처리
- **PGvector용 VectorStore Bean 이름은 `vectorStore` 사용 금지** (자동 설정과 충돌)
- **구버전 API 사용 금지** (`WebSecurityConfigurerAdapter`, jjwt 0.11 문법 등)
- AI 도구 사용 가능, 단 **본인 코드는 본인이 설명할 수 있어야 함** (발표 Q&A)
- **패키지·의존성 추가는 팀 공유 후** 진행, `package-lock.json` / `pom.xml` 변경 함께 커밋
- 패키지·DTO·예외는 위 "코드 컨벤션"을 따릅니다. 엔티티는 담당자만 만들고, 공통 파일은 팀장만 수정합니다.
