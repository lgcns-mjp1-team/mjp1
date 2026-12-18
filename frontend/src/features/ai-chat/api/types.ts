export interface ChatRequest {
  message: string;
  conversationId: string | null;
}

export interface JobPostingRef {
  jobPostingId: number;
  companyName: string;
  title: string;
}

export interface ChatResponse {
  conversationId: string;
  answer: string;
  jobPostings: JobPostingRef[] | null;
  talents: TalentCard[] | null;
}

export interface TalentCard {
  resumeId: number;
  name: string;
  email: string;
  careerYears: number;
  desiredJob: string;
  applied: 'O' | 'X' | null;
  recommendationReason: string;
}
