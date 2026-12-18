// 채용담당자 전체 지원자 API (내 모든 공고의 지원자)
import { api } from '@/lib/api';

export type ApplicationStatus = 'APPLIED' | 'PASSED' | 'REJECTED';

export type ReceivedApplication = {
  applicationId: number;
  jobPostingId: number;
  jobTitle: string;
  applicantName: string;
  resumeTitle: string;
  status: ApplicationStatus;
  statusLabel: string;
  appliedAt: string;
};

// 백엔드 PageResponse 와 같은 모양
export type ReceivedPage = {
  content: ReceivedApplication[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
};

// status 를 안 주면 전체
export function getReceivedApplications(
  status: ApplicationStatus | '',
  page: number,
  size = 10
): Promise<ReceivedPage> {
  const params = new URLSearchParams({ page: String(page), size: String(size) });
  if (status) params.set('status', status);
  return api(`/api/applications/received?${params.toString()}`);
}
