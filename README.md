<div align="center">

# 서비스 이름

LG CNS AM Inspire Camp 7기 미니프로젝트 5조 (6명 · 12/15 ~ 12/21)

</div>

<br>

## 산출물 문서

| 문서                   | 링크                                       |
| ---------------------- | ------------------------------------------ |
| 프로젝트 계획서        | [바로가기](docs/1.프로젝트계획서.md)       |
| 시스템 아키텍처 설계서 | [바로가기](docs/2.시스템아키텍쳐설계서.md) |
| 데이터베이스 설계서    | [바로가기](docs/3.데이터베이스설계서.md)   |
| API 설계서             | [바로가기](docs/4.API설계서.md)            |
| Backend 개발 명세서    | [바로가기](docs/5.Backend개발명세서.md)    |
| Frontend 개발 명세서   | [바로가기](docs/6.Frontend개발명세서.md)   |
| AI 모듈 연동 명세서    | [바로가기](docs/7.AI모듈연동명세서.md)     |

<br>

## 팀원

| 이름   | GitHub                                           | 역할 | 담당 기능 |
| ------ | ------------------------------------------------ | ---- | --------- |
| 김영섭 | [@yskim6559](https://github.com/yskim6559)       |      |           |
| 김지윤 | [@jiyun1006](https://github.com/jiyun1006)       |      |           |
| 백지원 | [@jiwon-lab](https://github.com/jiwon-lab)       |      |           |
| 신예진 | [@angella4724](https://github.com/angella4724)   |      |           |
| 이도경 | [@didrodldk](https://github.com/didrodldk)       |      |           |
| 함세현 | [@tpgusfpwjsem](https://github.com/tpgusfpwjsem) |      |           |

> 1인 1기능 원칙. 공통 파일 담당자는 [팀 규칙](#팀-규칙) 참고

## 서비스 소개

| 기능    | 경로                | 설명                        |
| ------- | ------------------- | --------------------------- |
| 인증    | `/login`, `/signup` | 회원가입, 로그인 (JWT)      |
| 기능1   |                     |                             |
| 기능2   |                     |                             |
| AI 챗봇 |                     | Chat + RAG + Tool 기반 챗봇 |

## 기술 스택

| 구분     | 사용 기술                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Backend  | ![Spring Boot](https://img.shields.io/badge/Spring_Boot_4.0-6DB33F?style=flat-square&logo=springboot&logoColor=white) ![Java](https://img.shields.io/badge/Java_17-007396?style=flat-square&logo=openjdk&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white) ![JWT](https://img.shields.io/badge/jjwt_0.12.7-000000?style=flat-square&logo=jsonwebtokens&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white) |
| AI       | ![Spring AI](https://img.shields.io/badge/Spring_AI_2.0.3-6DB33F?style=flat-square&logo=spring&logoColor=white) ![OpenAI](https://img.shields.io/badge/gpt--4o--mini-412991?style=flat-square&logo=openai&logoColor=white) ![Embedding](https://img.shields.io/badge/text--embedding--3--small-412991?style=flat-square&logo=openai&logoColor=white)                                                                                                                                                                                                                        |
| DB       | ![MariaDB](https://img.shields.io/badge/MariaDB-003545?style=flat-square&logo=mariadb&logoColor=white) ![PGvector](https://img.shields.io/badge/PostgreSQL_PGvector-4169E1?style=flat-square&logo=postgresql&logoColor=white)                                                                                                                                                                                                                                                                                                                                               |
| Frontend | ![Next.js](https://img.shields.io/badge/Next.js_16-000000?style=flat-square&logo=nextdotjs&logoColor=white) ![React](https://img.shields.io/badge/React_19-61DAFB?style=flat-square&logo=react&logoColor=black) ![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=flat-square&logo=typescript&logoColor=white) ![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS_4-06B6D4?style=flat-square&logo=tailwindcss&logoColor=white) ![shadcn/ui](https://img.shields.io/badge/shadcn%2Fui-000000?style=flat-square&logo=shadcnui&logoColor=white)        |
| 협업     | ![ESLint](https://img.shields.io/badge/ESLint-4B32C3?style=flat-square&logo=eslint&logoColor=white) ![Prettier](https://img.shields.io/badge/Prettier-F7B93E?style=flat-square&logo=prettier&logoColor=black) ![Husky](https://img.shields.io/badge/husky_+_lint--staged-000000?style=flat-square) ![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white)                                                                                                                                                                      |

## 시작하기

### 사전 준비

- JDK 17, Node.js (LTS), IntelliJ IDEA, VS Code, **Docker Desktop**
- DB(MariaDB, PGvector)는 Docker Compose로 실행하므로 따로 설치하지 않습니다.

```bash
git clone https://github.com/lgcns-mjp1-team/mjp1.git
cd mjp1
```

### DB 실행 (Docker)

> ⚠️ **로컬에 설치된 MariaDB 서비스를 먼저 꺼 주세요.** 켜져 있으면 3306 포트가 겹쳐서 앱이 로컬 MariaDB에 붙고 `Access denied for user ...@'localhost'` 에러가 납니다.
> 관리자 PowerShell: `Stop-Service MariaDB` (자동 시작 끄기: `Set-Service MariaDB -StartupType Manual`)
> 수업용 `rag-pgvector` 컨테이너가 떠 있다면 `docker stop rag-pgvector`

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
2. `BackendApplication` 실행 (`backend/.env`를 자동으로 읽음, 실행 위치가 `backend/`여야 함)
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
npm install                 # husky(커밋 전 lint-staged) 자동 설정
cp .env.example .env.local
npm run dev
```

- VS Code 추천 확장(Prettier, ESLint) 알림이 뜨면 Install 해 주세요.
- 저장 시 자동 포맷 → 커밋 시 lint-staged로 한 번 더 검사

### 환경변수

**Backend** (`backend/.env.example` → IntelliJ 실행 설정에 입력)

| 키                                        | 설명                                                             |
| ----------------------------------------- | ---------------------------------------------------------------- |
| `MARIADB_URL`                             | MariaDB 접속 주소 (`jdbc:mariadb://localhost:3306/appdb`)        |
| `MARIADB_USERNAME` / `MARIADB_PASSWORD`   | MariaDB 계정                                                     |
| `PGVECTOR_URL`                            | PGvector 접속 주소 (`jdbc:postgresql://localhost:5432/vectordb`) |
| `PGVECTOR_USERNAME` / `PGVECTOR_PASSWORD` | PGvector 계정                                                    |
| `OPENAI_API_KEY`                          | OpenAI API 키 (**백엔드에서만 사용, 프론트 노출 금지**)          |
| `JWT_SECRET`                              | JWT 서명용 비밀 값                                               |

**Frontend** (`frontend/.env.example` → `.env.local`로 복사)

| 키                    | 설명                                      |
| --------------------- | ----------------------------------------- |
| `NEXT_PUBLIC_API_URL` | 백엔드 API 주소 (`http://localhost:8080`) |

> `.env.example`만 커밋하고 `.env`, `.env.local`은 올리지 않습니다. 실제 값은 개인 DM으로 전달해 주세요. API 키는 AI 도구·공개 채널에 붙여 넣지 마세요.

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

### 데이터 모델

| 엔티티 | 설명 | 주요 필드 |
| ------ | ---- | --------- |
| User   | 회원 |           |
|        |      |           |

## 폴더 구조

```
mjp1/
├── backend/                    ← Spring Boot (Maven)
│   ├── .env.example
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/mjp1team/mjp1/
│       │   ├── BackendApplication.java
│       │   ├── global/         ← 공통 설정(Security, DataSource, 예외 처리 등)
│       │   ├── (도메인)/      ← 도메인별 패키지
│       │   └── ai/             ← Spring AI (Chat, RAG, Tool)
│       └── resources/
│           ├── application.properties
│           └── prompts/        ← 프롬프트 템플릿 (.st)
├── frontend/                   ← Next.js (App Router)
│   ├── .env.example
│   ├── app/                    ← 페이지
│   ├── components/             ← 화면 컴포넌트 (ui/는 shadcn)
│   └── lib/                    ← 공용 로직
└── README.md
```

> `global/`, 도메인 패키지, `prompts/`는 생성 예정. 구조가 정해지면 실제와 맞춰 주세요.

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

## 작업 흐름

1. main에서 `feature/기능명` 브랜치 생성 → 작업 → push
2. main으로 **PR** 생성
3. 리뷰 승인 후 머지

## PR 양식

PR 생성 시 아래 양식을 복사해서 써 주세요.

```markdown
## 작업 내용

-

## 확인

- [ ] 로컬에서 실행 확인 (백엔드 기동 / npm run build)
```

## PR 규칙

| PR                 | 리뷰      | 머지 방식                 |
| ------------------ | --------- | ------------------------- |
| `feature/*` → main | 팀원 승인 | **Create a merge commit** |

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

| 타입     | 의미                                    |
| -------- | --------------------------------------- |
| feat     | 새 기능                                 |
| feat(ai) | AI 기능 (Chat, RAG, Tool)               |
| fix      | 버그 수정                               |
| refactor | 기능 변화 없는 코드 개선                |
| docs     | 문서 수정                               |
| chore    | 설정, 패키지 등 기타                    |
| style    | 코드 포맷, 세미콜론 등 (동작 변화 없음) |
| test     | 테스트 코드                             |

- 제목은 `타입: 내용`, 50자 이내, 마침표 없이

### 커밋 자동 검사 (husky)

`frontend/`에서 `npm install`을 한 번 하면 **레포 전체**에 Git 훅이 설치됩니다. (백엔드만 작업해도 한 번은 꼭 실행)

| 시점                       | 하는 일                                                                            |
| -------------------------- | ---------------------------------------------------------------------------------- |
| 커밋 직전 (`pre-commit`)   | 스테이징된 프론트 파일에 ESLint · Prettier 자동 적용 (`.md`, `.json`, `.css` 포함) |
| 커밋 메시지 (`commit-msg`) | 아래 형식이 아니면 커밋 거부                                                       |

```
형식: 타입(범위): 내용      ← 범위는 생략 가능, 영어 소문자
타입: feat | fix | refactor | style | docs | chore | test
내용: 1~50자
```

```
✅ feat: 로그인 API 추가
✅ feat(ai): RAG 질의응답 추가
❌ 로그인 추가            (타입 없음)
❌ feat:로그인 추가       (콜론 뒤 공백 없음)
❌ Feat: 로그인 추가      (대문자)
```

> 거부되면 `❌ 커밋 메시지 형식이 틀렸어요` 메시지가 나옵니다. 메시지만 고쳐서 다시 커밋하면 됩니다.

## 팀 규칙

- **공통 파일은 담당자 1명만 수정** → 변경이 필요하면 담당자에게 요청해 주세요.

  | 파일                     | 담당자 |
  | ------------------------ | ------ |
  | `SecurityConfig`         |        |
  | `DataSourceConfig`       |        |
  | `application.properties` |        |
  | `pom.xml`                |        |

- **비밀 값은 환경변수로만** 관리, 코드·커밋에 포함 금지
- **프롬프트는 `.st` 파일로 분리**, 빈 입력·긴 입력은 LLM 호출 전 400 처리
- **PGvector용 VectorStore Bean 이름은 `vectorStore` 사용 금지** (자동 설정과 충돌)
- **구버전 API 사용 금지** (`WebSecurityConfigurerAdapter`, jjwt 0.11 문법 등)
- AI 도구 사용 가능, 단 **본인 코드는 본인이 설명할 수 있어야 함** (발표 Q&A)
- **패키지·의존성 추가는 팀 공유 후** 진행, `package-lock.json` / `pom.xml` 변경 함께 커밋
