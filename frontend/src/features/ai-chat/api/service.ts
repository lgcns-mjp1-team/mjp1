import { api } from '@/lib/api';

import type { ChatRequest, ChatResponse } from './types';

export async function sendChatMessage(request: ChatRequest): Promise<ChatResponse> {
  return api('/api/ai/chat', {
    method: 'POST',
    body: JSON.stringify(request)
  });
}
