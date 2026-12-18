// 공고 지원 API (구직자 전용)
// 지원하기 / 내 지원 목록 / 지원 상세(지원 당시 이력서) / 지원 취소
import type { Resume } from '@/lib/resume-api';

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080';

export type ApplicationStatus = 'APPLIED' | 'PASSED' | 'REJECTED';

// 지원 목록 한 줄
export type Application = {
  applicationId: number;
  jobPostingId: number;
  companyName: string;
  jobTitle: string;
  location: string;
  deadline: string;
  postingOpen: boolean; // 공고가 아직 모집 중인지
  status: ApplicationStatus;
  statusLabel: string; // "지원완료" 같은 한글 이름
  cancelable: boolean; // 취소 버튼을 보여 줄지
  resumeTitle: string;
  appliedAt: string;
};

// 지원 상세: 목록 정보 + 지원 당시 이력서
export type ApplicationDetail = {
  application: Application;
  resume: Resume;
};

// 채용담당자가 보는 지원자 이력서 (지원 당시 기준)
export type ApplicantResume = {
  applicationId: number;
  jobPostingId: number;
  jobTitle: string;
  applicantName: string;
  status: ApplicationStatus;
  statusLabel: string;
  appliedAt: string;
  resume: Resume;
};

// 백엔드 오류 메시지를 화면에 보여주기 위한 에러
export class ApplicationApiError extends Error {
  constructor(
    public status: number,
    message: string
  ) {
    super(message);
  }
}

// 로그인 때 받은 토큰을 Authorization 헤더로 보낸다 (이력서 API와 같은 방식)
function authHeader(): Record<string, string> {
  const token = typeof window !== 'undefined' ? localStorage.getItem('accessToken') : null;
  return token ? { Authorization: `Bearer ${token}` } : {};
}

async function request<T>(method: string, path: string): Promise<T> {
  const res = await fetch(`${API_URL}${path}`, {
    method,
    headers: { 'Content-Type': 'application/json', ...authHeader() }
  });
  if (res.status === 204) return undefined as T;
  const json = await res.json().catch(() => null);
  if (!res.ok) {
    const message = json?.error?.message ?? json?.message ?? '요청을 처리하지 못했습니다';
    throw new ApplicationApiError(res.status, message);
  }
  // 공통 응답 { success, data, message } 에서 data 만 꺼낸다
  return (json?.data ?? json) as T;
}

// 지원하기
export function applyToJobPosting(jobPostingId: number) {
  return request<Application>('POST', `/api/job-postings/${jobPostingId}/applications`);
}

// 내 지원 목록 (최근 지원 순)
export function getMyApplications() {
  return request<Application[]>('GET', '/api/applications/me');
}

// 지원 상세
export function getMyApplication(applicationId: number) {
  return request<ApplicationDetail>('GET', `/api/applications/me/${applicationId}`);
}

// 지원 취소
export function cancelApplication(applicationId: number) {
  return request<void>('DELETE', `/api/applications/me/${applicationId}`);
}

// 지원자 이력서 조회 (채용담당자용, 내 공고 지원자만)
export function getApplicantResume(applicationId: number) {
  return request<ApplicantResume>('GET', `/api/applications/${applicationId}/resume`);
}
