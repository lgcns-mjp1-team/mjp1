import { api } from '@/lib/api';

export type ApplicantStatus = 'APPLIED' | 'PASSED' | 'REJECTED';

export type Applicant = {
  applicationId: number;
  resumeId: number;
  applicantName: string;
  resumeTitle: string;
  status: ApplicantStatus;
  appliedAt: string;
};

export type ApplicantPage = {
  content: Applicant[];
  number: number;
  totalPages: number;
  totalElements: number;
  first: boolean;
  last: boolean;
};

export function getApplicants(postingId: number, page = 0, size = 5): Promise<ApplicantPage> {
  return api(`/api/job-postings/${postingId}/applications?page=${page}&size=${size}`);
}

export function changeApplicantStatus(
  applicationId: number,
  status: 'PASSED' | 'REJECTED'
): Promise<Applicant> {
  return api(`/api/applications/${applicationId}/status`, {
    method: 'PATCH',
    body: JSON.stringify({ status })
  });
}
