'use client';

import Link from 'next/link';
import { useState } from 'react';
import { Button } from '@/components/ui/button';
import { applyToJobPosting, ApplicationApiError } from '@/lib/application-api';

// 공고 상세 화면에 넣는 "지원하기" 버튼
// 사용 예) <ApplyButton jobPostingId={posting.id} />
export function ApplyButton({ jobPostingId }: { jobPostingId: number }) {
  const [state, setState] = useState<'idle' | 'loading' | 'done'>('idle');
  const [error, setError] = useState('');
  const [needResume, setNeedResume] = useState(false);

  async function handleApply() {
    if (!confirm('지금 등록된 이력서로 지원할까요?')) return;
    setState('loading');
    setError('');
    try {
      await applyToJobPosting(jobPostingId);
      setState('done');
    } catch (e) {
      setState('idle');
      setError(e instanceof Error ? e.message : '지원하지 못했습니다');
      // 이력서가 없어서 실패하면 이력서 작성 링크를 보여 준다
      setNeedResume(e instanceof ApplicationApiError && e.status === 400);
    }
  }

  if (state === 'done') {
    return (
      <div className='flex items-center gap-3 text-sm'>
        <span className='font-medium text-primary'>지원이 완료되었습니다.</span>
        <Link href='/dashboard/applications' className='underline'>
          내 지원 현황 보기
        </Link>
      </div>
    );
  }

  return (
    <div className='flex flex-col gap-2'>
      <Button onClick={handleApply} disabled={state === 'loading'}>
        {state === 'loading' ? '지원 중...' : '지원하기'}
      </Button>
      {error && (
        <p className='text-sm text-destructive'>
          {error}{' '}
          {needResume && (
            <Link href='/dashboard/resume/edit' className='underline'>
              이력서 작성하기
            </Link>
          )}
        </p>
      )}
    </div>
  );
}
