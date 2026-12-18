'use client';

import { useEffect, useRef, useState } from 'react';
import type { ReactElement } from 'react';
import { useMutation } from '@tanstack/react-query';
import Link from 'next/link';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';

import { Icons } from '@/components/icons';
import { Button } from '@/components/ui/button';
import { Textarea } from '@/components/ui/textarea';
import { cn } from '@/lib/utils';
import { useMeStore } from '@/stores/me';

import { aiChatMutations } from '../api/queries';
import type { JobPostingRef, TalentCard } from '../api/types';

interface ChatMessage {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  jobPostings?: JobPostingRef[];
  talents?: TalentCard[];
}

// 구직자 추천 질문
const SUGGESTED_QUESTIONS = [
  {
    title: '채용공고 추천',
    question: '내 이력서에 맞는 공고를 추천해 줘.',
    prompt: '내 이력서를 기준으로 적합한 채용공고를 추천해 줘.'
  },
  {
    title: '경쟁자들의 스펙이 궁금해',
    question: '다른 지원자들의 스펙을 내 이력서와 비교해 줘.',
    prompt:
      '내가 지원한 채용공고를 먼저 조회하고, 최대 3개 공고의 다른 지원자들의 평균 경력, 주요 보유 기술과 자격증을 내 이력서와 비교해 줘. 보완하면 좋을 기술과 자격증도 알려줘. 제공되지 않은 통계는 추측하지 마. 지원 내역이 없다면 맞춤 채용공고를 추천해 줘.'
  }
];
//채용 담당자용 질문
const RECRUITER_QUESTIONS = [
  {
    title: '맞춤 인재 추천',
    question: '내 채용공고에 적합한 인재를 추천해 줘.',
    prompt: '내 채용공고 기준으로 적합한 인재를 추천해 줘.'
  }
];

export function AiChat(): ReactElement {
  // 로그인 회원 정보 및 역할 확인
  const me = useMeStore((state) => state.me);
  const isRecruiter = me?.role === 'RECRUITER';

  // 회원 역할에 따른 추천 질문
  const suggestedQuestions = isRecruiter
    ? RECRUITER_QUESTIONS
    : me?.role === 'SEEKER'
      ? SUGGESTED_QUESTIONS
      : [];

  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [input, setInput] = useState('');
  const [conversationId, setConversationId] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const bottomRef = useRef<HTMLDivElement>(null);

  // 통합 AI API 호출
  const chatMutation = useMutation({
    ...aiChatMutations.send(),

    onSuccess: (response) => {
      setConversationId(response.conversationId);

      const aiMessage: ChatMessage = {
        id: crypto.randomUUID(),
        role: 'assistant',
        content: response.answer,
        jobPostings: response.jobPostings ?? [],
        talents: response.talents ?? []
      };

      setMessages((previous) => [...previous, aiMessage]);
    },

    onError: (error) => {
      setError(error.message || 'AI 응답을 가져오지 못했습니다.');
    }
  });

  const isPending = chatMutation.isPending;

  // 메시지 추가 시 자동 스크롤
  useEffect(() => {
    bottomRef.current?.scrollIntoView({
      behavior: 'smooth'
    });
  }, [messages, isPending, error]);

  // 메시지 전송
  function handleSend(question: string, displayQuestion?: string): void {
    const content = question.trim();

    if (!content || isPending || !me) return;

    if (content.length > 500) {
      setError('질문은 500자 이내로 입력해 주세요.');
      return;
    }

    setError(null);

    const userMessage: ChatMessage = {
      id: crypto.randomUUID(),
      role: 'user',
      content: displayQuestion ?? content
    };

    setMessages((previous) => [...previous, userMessage]);
    setInput('');

    chatMutation.mutate({
      message: content,
      conversationId
    });
  }

  // 새 대화 시작
  function handleReset(): void {
    if (isPending) return;

    setMessages([]);
    setInput('');
    setConversationId(null);
    setError(null);
    chatMutation.reset();
  }

  return (
    <div className='bg-background flex min-h-0 flex-1 flex-col rounded-xl border'>
      {/* 상단 헤더 */}
      <div className='flex items-center justify-between border-b px-5 py-4'>
        <div className='flex items-center gap-2'>
          <Icons.sparkles className='size-5' />

          <span className='text-base font-semibold'>AI 어시스턴트</span>
        </div>

        <Button variant='outline' size='sm' disabled={isPending} onClick={handleReset}>
          <Icons.add className='size-4' />
          새 대화
        </Button>
      </div>

      {/* 대화 영역 */}
      <div className='min-h-0 flex-1 overflow-y-auto'>
        {messages.length === 0 ? (
          /* 초기 화면 */
          <div className='mx-auto flex h-full min-h-80 max-w-2xl flex-col items-center justify-center gap-6 p-6'>
            <div className='bg-muted rounded-2xl p-4'>
              <Icons.sparkles className='size-9' />
            </div>

            <div className='space-y-2 text-center'>
              {/* 구직자 및 채용담당자 공통 제목 */}
              <h2 className='text-3xl font-semibold tracking-tight'>무엇을 도와드릴까요?</h2>
            </div>

            {/* 회원 정보 확인 */}
            {!me ? (
              <p role='status' className='text-muted-foreground text-sm'>
                회원 정보를 확인하고 있습니다.
              </p>
            ) : (
              /* 회원 역할별 추천 질문 */
              <div className={cn('grid w-full gap-3', isRecruiter ? 'max-w-md' : 'sm:grid-cols-2')}>
                {suggestedQuestions.map((item) => (
                  <Button
                    key={item.title}
                    variant='outline'
                    className='h-auto min-w-0 flex-col items-start gap-2 p-5 text-left whitespace-normal'
                    onClick={() => handleSend(item.prompt, item.question)}
                  >
                    <span className='text-xl font-semibold'>{item.title}</span>

                    <span className='text-muted-foreground text-base'>{item.question}</span>
                  </Button>
                ))}
              </div>
            )}
          </div>
        ) : (
          /* 채팅 메시지 목록 */
          <div className='mx-auto max-w-3xl space-y-8 px-5 py-8'>
            {messages.map((message) => (
              <div
                key={message.id}
                className={cn(
                  'flex gap-3',
                  message.role === 'user' ? 'justify-end' : 'justify-start'
                )}
              >
                {/* AI 아이콘 */}
                {message.role === 'assistant' && (
                  <div className='bg-muted flex size-9 shrink-0 items-center justify-center rounded-xl'>
                    <Icons.sparkles className='size-5' />
                  </div>
                )}

                <div
                  className={cn(
                    'min-w-0',
                    message.role === 'user'
                      ? 'bg-muted max-w-[85%] rounded-2xl px-4 py-3'
                      : 'flex-1 space-y-4'
                  )}
                >
                  {/* AI 응답 Markdown 렌더링 */}
                  {message.role === 'assistant' ? (
                    <div className='space-y-3 text-base leading-relaxed wrap-break-word [&_h1]:text-2xl [&_h1]:font-bold [&_h2]:text-xl [&_h2]:font-semibold [&_h3]:text-lg [&_h3]:font-semibold [&_strong]:font-semibold [&_ul]:list-disc [&_ul]:list-outside [&_ul]:pl-6 [&_ol]:list-decimal [&_ol]:list-outside [&_ol]:pl-6 [&_li]:list-item [&_li]:my-1 [&_li::marker]:text-foreground [&_ol>li]:mb-4 [&_table]:w-full [&_th]:border [&_th]:bg-muted [&_th]:p-2 [&_td]:border [&_td]:p-2 [&_a]:underline'>
                      <ReactMarkdown
                        remarkPlugins={[remarkGfm]}
                        skipHtml
                        disallowedElements={['img']}
                      >
                        {message.content}
                      </ReactMarkdown>
                    </div>
                  ) : (
                    <div className='text-base leading-relaxed whitespace-pre-wrap wrap-break-word'>
                      {message.content}
                    </div>
                  )}
                  {/* 채용담당자 추천 인재 카드 */}
                  {isRecruiter && message.talents && message.talents.length > 0 && (
                    <div className='grid gap-2'>
                      {message.talents.map((talent, index) => (
                        <Link
                          key={talent.resumeId}
                          href={`/dashboard/resumes/${talent.resumeId}`}
                          className='hover:bg-muted flex items-start justify-between gap-3 rounded-xl border p-4 transition-colors'
                        >
                          <div className='min-w-0 space-y-1'>
                            <div className='flex items-center gap-2'>
                              <span className='text-muted-foreground text-sm'>{index + 1}</span>

                              <p className='text-base font-semibold'>{talent.name}</p>

                              {talent.applied && (
                                <span
                                  className={cn(
                                    'rounded-full border px-2 py-0.5 text-xs',
                                    talent.applied === 'O'
                                      ? 'bg-primary text-primary-foreground'
                                      : 'text-muted-foreground'
                                  )}
                                >
                                  {talent.applied === 'O' ? '지원함' : '미지원'}
                                </span>
                              )}
                            </div>

                            <p className='text-muted-foreground text-sm'>{talent.email}</p>

                            <p className='text-sm'>
                              {talent.careerYears === 0 ? '신입' : `경력 ${talent.careerYears}년`} ·{' '}
                              {talent.desiredJob}
                            </p>

                            <p className='text-sm'>{talent.recommendationReason}</p>
                          </div>

                          <Icons.chevronRight className='size-5 shrink-0' />
                        </Link>
                      ))}
                    </div>
                  )}

                  {/* 구직자 추천 공고 상세 페이지 연결 */}
                  {!isRecruiter && message.jobPostings && message.jobPostings.length > 0 && (
                    <div className='grid gap-2'>
                      {message.jobPostings.map((posting) => (
                        <Link
                          key={posting.jobPostingId}
                          href={`/dashboard/jobs/${posting.jobPostingId}`}
                          className='hover:bg-muted flex items-center justify-between gap-3 rounded-xl border p-4 transition-colors'
                        >
                          <div className='min-w-0 space-y-1'>
                            <p className='text-muted-foreground text-sm'>{posting.companyName}</p>

                            <p className='text-base font-semibold'>{posting.title}</p>
                          </div>

                          <Icons.chevronRight className='size-5 shrink-0' />
                        </Link>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            ))}

            {/* AI 응답 로딩 */}
            {isPending && (
              <div className='flex items-center gap-3'>
                <div className='bg-muted flex size-9 items-center justify-center rounded-xl'>
                  <Icons.sparkles className='size-5' />
                </div>

                <div
                  role='status'
                  className='text-muted-foreground flex items-center gap-2 text-sm'
                >
                  <Icons.spinner className='size-4 animate-spin' />
                  답변을 작성하고 있습니다.
                </div>
              </div>
            )}

            {/* 오류 메시지 */}
            {error && (
              <div role='alert' className='text-destructive rounded-xl border p-4 text-sm'>
                {error}
              </div>
            )}

            <div ref={bottomRef} />
          </div>
        )}
      </div>

      {/* 질문 입력창 */}
      <div className='px-4 py-5'>
        <div className='bg-muted mx-auto flex max-w-3xl items-center gap-2 rounded-2xl border p-2'>
          <Textarea
            value={input}
            onChange={(event) => setInput(event.target.value)}
            placeholder='질문을 입력해 주세요.'
            aria-label='질문 입력'
            rows={1}
            maxLength={500}
            disabled={isPending || !me}
            className='h-10 min-h-10 field-sizing-fixed resize-none border-0 bg-transparent px-3 py-2 text-base leading-6 shadow-none focus-visible:ring-0 md:text-base dark:bg-transparent'
            onKeyDown={(event) => {
              if (event.key === 'Enter' && !event.shiftKey && !event.nativeEvent.isComposing) {
                event.preventDefault();
                handleSend(input);
              }
            }}
          />

          <Button
            size='icon'
            isLoading={isPending}
            disabled={!input.trim() || isPending || !me}
            aria-label='메시지 전송'
            onClick={() => handleSend(input)}
          >
            <Icons.send className='size-5' />
          </Button>
        </div>
      </div>
    </div>
  );
}
