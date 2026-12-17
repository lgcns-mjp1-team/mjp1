export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface ApiEnvelope<T> {
  success?: boolean;
  data?: T;
  message?: string;
}

export interface JobSummaryResponse {
  id: number;
  companyName: string;
  title: string;
  requiredSkills: string[];
  careerYears: number | null;
  location: string;
  deadline: string | null;
}

export interface ResumeSummaryResponse {
  id: number;
  candidateName: string;
  title: string;
  skills: string[];
  careerYears: number | null;
  location: string;
  updatedAt: string | null;
}

export interface JobSearchParams {
  keyword?: string;
  skill?: string;
  location?: string;
  maxCareer?: number;
  page?: number;
  size?: number;
  sort?: string;
}

export interface ResumeSearchParams {
  keyword?: string;
  skill?: string;
  minCareer?: number;
  page?: number;
  size?: number;
  sort?: string;
}

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080';

function getStoredAccessToken(): string | null {
  if (typeof window === 'undefined') {
    return null;
  }
  const token = window.localStorage.getItem('accessToken');
  if (!token || token === 'undefined' || token === 'null') {
    return null;
  }
  return token;
}

function buildQuery(params: Record<string, string | number | undefined>): string {
  const sp = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && String(value).trim() !== '') {
      sp.set(key, String(value));
    }
  });
  const qs = sp.toString();
  return qs ? `?${qs}` : '';
}

async function requestSearch<T>(path: string, token?: string): Promise<PageResponse<T>> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json'
  };

  const resolvedToken = token ?? getStoredAccessToken();
  if (resolvedToken) {
    headers.Authorization = `Bearer ${resolvedToken}`;
  }

  const res = await fetch(`${API_BASE_URL}${path}`, {
    method: 'GET',
    headers,
    cache: 'no-store'
  });

  if (!res.ok) {
    throw new Error(`검색 요청 실패 (HTTP ${res.status})`);
  }

  const json = (await res.json()) as PageResponse<T> | ApiEnvelope<PageResponse<T>>;
  if ('data' in json && json.data) {
    return json.data;
  }
  return json as PageResponse<T>;
}

export function fetchJobSearch(params: JobSearchParams, token?: string) {
  const qs = buildQuery({
    keyword: params.keyword,
    skill: params.skill,
    location: params.location,
    maxCareer: params.maxCareer,
    page: params.page ?? 0,
    size: params.size ?? 10,
    sort: params.sort
  });
  return requestSearch<JobSummaryResponse>(`/api/search/jobs${qs}`, token);
}

export function fetchResumeSearch(params: ResumeSearchParams, token?: string) {
  const qs = buildQuery({
    keyword: params.keyword,
    skill: params.skill,
    minCareer: params.minCareer,
    page: params.page ?? 0,
    size: params.size ?? 10,
    sort: params.sort
  });
  return requestSearch<ResumeSummaryResponse>(`/api/search/resumes${qs}`, token);
}
