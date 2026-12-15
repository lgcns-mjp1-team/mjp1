// 이력서 API 호출 모음
// USE_MOCK = true 이면 백엔드 없이 브라우저 localStorage 에 저장해서 화면만 확인한다.
// false 이면 실제 백엔드(localhost:8080)를 부른다.

export const USE_MOCK = false;

// TODO(임시): 로그인 기능이 나오기 전이라 회원 번호를 X-User-Id 헤더로 보낸다.
// 1 = 내 테스트용 회원. 1001~1030 으로 바꾸면 샘플 이력서를 볼 수 있다.
// 로그인 기능이 나오면 이 값과 헤더는 지우고 토큰만 보낸다.
const TEMP_USER_ID = 1;

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
const MOCK_KEY = "mock-resume";

export type CareerType = "NEW" | "EXPERIENCED";

// 학력 한 줄
export type Education = {
  schoolType: string; // 고등학교 / 대학(2,3년) / 대학교(4년) / 대학원
  schoolName: string;
  major: string;
  startDate: string; // "2020-03"
  endDate: string;
  graduationStatus: string; // 졸업 / 졸업예정 / 재학중 / 휴학 / 중퇴
  gpa: string;
};

// 경력 한 줄
export type Career = {
  companyName: string;
  department: string;
  position: string;
  startDate: string;
  endDate: string;
  currentlyEmployed: boolean;
  duties: string;
};

// 자격증·어학 한 줄
export type Certificate = {
  name: string;
  issuer: string;
  score: string;
  acquiredDate: string;
};

// 인턴·대외활동·교육이수 한 줄
export type Activity = {
  activityType: string; // 인턴 / 대외활동 / 교육이수 / 프로젝트 / 수상
  name: string;
  startDate: string;
  endDate: string;
  description: string;
};

export type ResumeRequest = {
  title: string;
  careerType: CareerType;
  desiredJob: string;
  desiredLocation: string;
  employmentType: string;
  desiredSalary: string;
  skills: string;
  portfolioUrl: string;
  educations: Education[];
  careers: Career[];
  certificates: Certificate[];
  activities: Activity[];
  coverLetter: string;
  isPublic: boolean;
};

export type Resume = ResumeRequest & {
  id: number;
  createdAt: string;
  updatedAt: string;
};

// 백엔드는 빈 값을 null 로 돌려주므로, 화면에서 쓰기 좋게 "" 로 바꾼다
export function toRequest(r: Resume): ResumeRequest {
  const s = (v: string | null | undefined) => v ?? "";
  return {
    title: r.title,
    careerType: r.careerType,
    desiredJob: r.desiredJob,
    desiredLocation: s(r.desiredLocation),
    employmentType: s(r.employmentType),
    desiredSalary: s(r.desiredSalary),
    skills: r.skills,
    portfolioUrl: s(r.portfolioUrl),
    educations: (r.educations ?? []).map((e) => ({
      ...e,
      major: s(e.major),
      startDate: s(e.startDate),
      endDate: s(e.endDate),
      gpa: s(e.gpa),
    })),
    careers: (r.careers ?? []).map((c) => ({
      ...c,
      department: s(c.department),
      position: s(c.position),
      endDate: s(c.endDate),
      duties: s(c.duties),
    })),
    certificates: (r.certificates ?? []).map((c) => ({
      ...c,
      issuer: s(c.issuer),
      score: s(c.score),
      acquiredDate: s(c.acquiredDate),
    })),
    activities: (r.activities ?? []).map((a) => ({
      ...a,
      startDate: s(a.startDate),
      endDate: s(a.endDate),
      description: s(a.description),
    })),
    coverLetter: r.coverLetter,
    isPublic: r.isPublic,
  };
}

// 백엔드 오류 메시지를 화면에 보여주기 위한 에러
export class ApiError extends Error {
  constructor(
    public status: number,
    message: string,
  ) {
    super(message);
  }
}

// TODO: 팀 공통 토큰 저장 방식으로 교체
function authHeader(): Record<string, string> {
  const token = typeof window !== "undefined" ? localStorage.getItem("accessToken") : null;
  const headers: Record<string, string> = { "X-User-Id": String(TEMP_USER_ID) };
  if (token) headers.Authorization = `Bearer ${token}`;
  return headers;
}

async function request<T>(method: string, body?: unknown): Promise<T> {
  const res = await fetch(`${API_URL}/api/resumes/me`, {
    method,
    headers: { "Content-Type": "application/json", ...authHeader() },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (res.status === 204) return undefined as T;
  const json = await res.json().catch(() => null);
  if (!res.ok) {
    const message = json?.error?.message ?? json?.message ?? "요청을 처리하지 못했습니다";
    throw new ApiError(res.status, message);
  }
  // 공통 응답 { success, data, message } 이면 data 만 꺼낸다
  return (json?.data ?? json) as T;
}

// ===== 가짜(mock) 저장소 =====
function mockLoad(): Resume | null {
  const raw = localStorage.getItem(MOCK_KEY);
  return raw ? (JSON.parse(raw) as Resume) : null;
}

function mockSave(req: ResumeRequest, prev: Resume | null): Resume {
  const now = new Date().toISOString().slice(0, 19);
  const saved: Resume = {
    ...req,
    id: prev?.id ?? 1,
    createdAt: prev?.createdAt ?? now,
    updatedAt: now,
  };
  localStorage.setItem(MOCK_KEY, JSON.stringify(saved));
  return saved;
}

// ===== 화면에서 쓰는 함수 =====

// 내 이력서 조회. 없으면 null
export async function getMyResume(): Promise<Resume | null> {
  if (USE_MOCK) return mockLoad();
  try {
    return await request<Resume>("GET");
  } catch (e) {
    if (e instanceof ApiError && e.status === 404) return null;
    throw e;
  }
}

export async function createMyResume(req: ResumeRequest): Promise<Resume> {
  if (USE_MOCK) {
    if (mockLoad()) throw new ApiError(409, "이미 등록된 이력서가 있습니다");
    return mockSave(req, null);
  }
  return request<Resume>("POST", req);
}

export async function updateMyResume(req: ResumeRequest): Promise<Resume> {
  if (USE_MOCK) {
    const prev = mockLoad();
    if (!prev) throw new ApiError(404, "등록된 이력서가 없습니다");
    return mockSave(req, prev);
  }
  return request<Resume>("PUT", req);
}

export async function deleteMyResume(): Promise<void> {
  if (USE_MOCK) {
    localStorage.removeItem(MOCK_KEY);
    return;
  }
  return request<void>("DELETE");
}
