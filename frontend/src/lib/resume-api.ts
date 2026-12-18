// 이력서 API 호출 모음
// USE_MOCK = true 이면 백엔드 없이 브라우저 localStorage 에 저장해서 화면만 확인한다.
// false 이면 실제 백엔드(localhost:8080)를 부른다.

export const USE_MOCK = false;

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080';
// 연습 모드(USE_MOCK = true)일 때 브라우저(localStorage)에 저장하는 이름
const MOCK_KEY = 'mock-resume';

export type CareerType = 'NEW' | 'EXPERIENCED';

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
  careerYears?: number; // 총 경력(년), 서버가 경력 목록으로 계산
  createdAt: string;
  updatedAt: string;
};

// 백엔드는 빈 값을 null 로 돌려주므로, 화면에서 쓰기 좋게 "" 로 바꾼다
function orEmpty(v: string | null | undefined) {
  return v ?? '';
}

export function toRequest(r: Resume): ResumeRequest {
  return {
    title: r.title,
    careerType: r.careerType,
    desiredJob: r.desiredJob,
    desiredLocation: orEmpty(r.desiredLocation),
    employmentType: orEmpty(r.employmentType),
    desiredSalary: orEmpty(r.desiredSalary),
    skills: r.skills,
    portfolioUrl: orEmpty(r.portfolioUrl),
    educations: (r.educations ?? []).map((e) => ({
      ...e,
      major: orEmpty(e.major),
      startDate: orEmpty(e.startDate),
      endDate: orEmpty(e.endDate),
      gpa: orEmpty(e.gpa)
    })),
    careers: (r.careers ?? []).map((c) => ({
      ...c,
      department: orEmpty(c.department),
      position: orEmpty(c.position),
      endDate: orEmpty(c.endDate),
      duties: orEmpty(c.duties)
    })),
    certificates: (r.certificates ?? []).map((c) => ({
      ...c,
      issuer: orEmpty(c.issuer),
      score: orEmpty(c.score),
      acquiredDate: orEmpty(c.acquiredDate)
    })),
    activities: (r.activities ?? []).map((a) => ({
      ...a,
      startDate: orEmpty(a.startDate),
      endDate: orEmpty(a.endDate),
      description: orEmpty(a.description)
    })),
    coverLetter: r.coverLetter,
    isPublic: r.isPublic
  };
}

// 백엔드 오류 메시지를 화면에 보여주기 위한 에러
export class ApiError extends Error {
  constructor(
    public status: number,
    message: string
  ) {
    super(message);
  }
}

// 로그인 때 받은 토큰을 Authorization 헤더로 보낸다
// TODO: 팀 프론트 로그인(김지윤 님)이 토큰을 저장하는 이름이 "accessToken" 이 아니면 맞춰서 바꾸기
function authHeader(): Record<string, string> {
  const token = typeof window !== 'undefined' ? localStorage.getItem('accessToken') : null;
  return token ? { Authorization: `Bearer ${token}` } : {};
}

async function request<T>(method: string, body?: unknown): Promise<T> {
  const res = await fetch(`${API_URL}/api/resumes/me`, {
    method,
    headers: { 'Content-Type': 'application/json', ...authHeader() },
    body: body ? JSON.stringify(body) : undefined
  });
  if (res.status === 204) return undefined as T;
  const json = await res.json().catch(() => null);
  if (!res.ok) {
    const message = json?.error?.message ?? json?.message ?? '요청을 처리하지 못했습니다';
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
    updatedAt: now
  };
  localStorage.setItem(MOCK_KEY, JSON.stringify(saved));
  return saved;
}

// ===== 화면에서 쓰는 함수 =====

// 내 이력서 조회. 없으면 null
export async function getMyResume(): Promise<Resume | null> {
  if (USE_MOCK) return mockLoad();
  try {
    return await request<Resume>('GET');
  } catch (e) {
    if (e instanceof ApiError && e.status === 404) return null;
    throw e;
  }
}

export async function createMyResume(req: ResumeRequest): Promise<Resume> {
  if (USE_MOCK) {
    if (mockLoad()) throw new ApiError(409, '이미 등록된 이력서가 있습니다');
    return mockSave(req, null);
  }
  return request<Resume>('POST', req);
}

export async function updateMyResume(req: ResumeRequest): Promise<Resume> {
  if (USE_MOCK) {
    const prev = mockLoad();
    if (!prev) throw new ApiError(404, '등록된 이력서가 없습니다');
    return mockSave(req, prev);
  }
  return request<Resume>('PUT', req);
}

export async function deleteMyResume(): Promise<void> {
  if (USE_MOCK) {
    localStorage.removeItem(MOCK_KEY);
    return;
  }
  return request<void>('DELETE');
}

// ===== 채용담당자용: 공개 이력서 보기 =====

export type PublicResume = {
  ownerName: string; // 이력서 작성자 이름
  resume: Resume;
};

// 공개 이력서 하나 조회 (비공개거나 없으면 404)
export async function getPublicResume(resumeId: number): Promise<PublicResume> {
  const res = await fetch(`${API_URL}/api/resumes/${resumeId}`, {
    headers: { 'Content-Type': 'application/json', ...authHeader() }
  });
  const json = await res.json().catch(() => null);
  if (!res.ok) {
    throw new ApiError(res.status, json?.error?.message ?? '이력서를 불러오지 못했습니다');
  }
  return json.data as PublicResume;
}
