'use client';

import Link from 'next/link';
import { useEffect, useState } from 'react';
import { toast } from 'sonner';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle
} from '@/components/ui/alert-dialog';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import {
  applyToJobPosting,
  ApplicationApiError,
  getMyApplications,
  type Application
} from '@/lib/application-api';

// 내 지원 내역에서 이 공고에 지원한 기록을 찾는다 (없으면 null)
async function findMyApplication(jobPostingId: number) {
  const list = await getMyApplications();
  return list.find((a) => a.jobPostingId === jobPostingId) ?? null;
}

// 공고 상세 화면에 넣는 "지원하기" 버튼
// 사용 예) <ApplyButton jobPostingId={posting.id} />
// 이미 지원한 공고면 버튼 대신 지원 상태와 "지원 내역 보기" 링크를 보여 준다
export function ApplyButton({ jobPostingId }: { jobPostingId: number }) {
  const [state, setState] = useState<'checking' | 'idle' | 'loading'>('checking');
  const [applied, setApplied] = useState<Application | null>(null);
  const [error, setError] = useState('');
  const [needResume, setNeedResume] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);

  // 화면이 열릴 때 이미 지원했는지 확인
  useEffect(() => {
    let ignore = false;
    findMyApplication(jobPostingId)
      .then((found) => {
        if (!ignore) setApplied(found);
      })
      .catch(() => {
        // 확인에 실패해도 버튼은 보여 준다 (지원할 때 서버가 중복을 막음)
      })
      .finally(() => {
        if (!ignore) setState('idle');
      });
    return () => {
      ignore = true;
    };
  }, [jobPostingId]);

  async function handleApply() {
    setState('loading');
    setError('');
    setNeedResume(false);
    try {
      await applyToJobPosting(jobPostingId);
      setApplied(await findMyApplication(jobPostingId));
      toast.success('지원이 완료됐어요');
    } catch (e) {
      // 409 = 이미 지원한 공고 → 지원 상태를 다시 불러와 보여 준다
      const found =
        e instanceof ApplicationApiError && e.status === 409
          ? await findMyApplication(jobPostingId).catch(() => null)
          : null;
      if (found) {
        setApplied(found);
      } else {
        setError(e instanceof Error ? e.message : '지원하지 못했습니다');
        // 이력서가 없어서 실패하면 이력서 작성 링크를 보여 준다
        setNeedResume(e instanceof ApplicationApiError && e.status === 400);
      }
    }
    setState('idle');
  }

  if (state === 'checking') {
    return (
      <Button variant='outline' disabled>
        확인 중...
      </Button>
    );
  }

  if (applied) {
    return (
      <div className='flex items-center gap-3 text-sm'>
        <Badge variant='secondary'>{applied.statusLabel}</Badge>
        <Link href={`/dashboard/applications/${applied.applicationId}`} className='underline'>
          지원 내역 보기
        </Link>
      </div>
    );
  }

  return (
    <div className='flex flex-col gap-2'>
      <Button onClick={() => setConfirmOpen(true)} disabled={state === 'loading'}>
        {state === 'loading' ? '지원 중...' : '지원하기'}
      </Button>
      <AlertDialog open={confirmOpen} onOpenChange={setConfirmOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>지원하시겠어요?</AlertDialogTitle>
            <AlertDialogDescription>지금 등록된 이력서로 지원합니다.</AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>취소</AlertDialogCancel>
            <AlertDialogAction onClick={handleApply}>지원하기</AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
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
