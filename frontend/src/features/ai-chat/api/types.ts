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
}
