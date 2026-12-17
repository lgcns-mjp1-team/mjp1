'use client';

import Link from 'next/link';
import { useEffect, useState } from 'react';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import {
  cancelApplication,
  getMyApplications,
  type Application,
  type ApplicationStatus
} from '@/lib/application-api';

// 상태별 배지 색
const statusVariant: Record<ApplicationStatus, 'secondary' | 'default' | 'destructive'> = {
  APPLIED: 'secondary',
  PASSED: 'default',
  REJECTED: 'destructive'
};

// 내 지원 현황
export default function MyApplicationsPage() {
  const [items, setItems] = useState<Application[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getMyApplications()
      .then(setItems)
      .catch((e) => setError(e instanceof Error ? e.message : '불러오기 실패'))
      .finally(() => setLoading(false));
  }, []);

  async function handleCancel(item: Application) {
    if (!confirm(`${item.companyName} 지원을 취소할까요?`)) return;
    try {
      await cancelApplication(item.applicationId);
      setItems((prev) => prev.filter((a) => a.applicationId !== item.applicationId));
    } catch (e) {
      alert(e instanceof Error ? e.message : '취소하지 못했습니다');
    }
  }

  // 상단 요약: 전체 / 상태별 개수
  const count = (s: ApplicationStatus) => items.filter((a) => a.status === s).length;

  if (loading) return <main className='mx-auto max-w-3xl px-4 py-10'>불러오는 중...</main>;

  return (
    <main className='mx-auto w-full max-w-3xl px-4 py-10'>
      <Link href='/dashboard/mypage' className='text-sm text-muted-foreground hover:underline'>
        ‹ 마이페이지
      </Link>
      <h1 className='mt-2 text-2xl font-semibold'>내 지원 현황</h1>
      <p className='mb-6 text-sm text-muted-foreground'>
        전체 {items.length}건 · 지원완료 {count('APPLIED')} · 서류합격 {count('PASSED')} · 불합격{' '}
        {count('REJECTED')}
      </p>

      {error && <p className='mb-4 text-sm text-destructive'>{error}</p>}

      {!error && items.length === 0 && (
        <div className='rounded-lg border p-8 text-center text-sm text-muted-foreground'>
          아직 지원한 공고가 없습니다.
        </div>
      )}

      <ul className='flex flex-col gap-3'>
        {items.map((a) => (
          <li key={a.applicationId} className='rounded-lg border p-4'>
            <div className='flex items-start justify-between gap-4'>
              <div className='flex flex-col gap-1'>
                <div className='flex items-center gap-2'>
                  <span className='text-sm text-muted-foreground'>{a.companyName}</span>
                  <Badge variant={statusVariant[a.status]}>{a.statusLabel}</Badge>
                  {!a.postingOpen && <Badge variant='outline'>공고 마감</Badge>}
                </div>
                <Link
                  href={`/dashboard/applications/${a.applicationId}`}
                  className='font-medium hover:underline'
                >
                  {a.jobTitle}
                </Link>
                <p className='text-xs text-muted-foreground'>
                  {a.location} · 마감 {a.deadline} · 지원일 {a.appliedAt.slice(0, 10)}
                </p>
                <p className='text-xs text-muted-foreground'>제출 이력서: {a.resumeTitle}</p>
              </div>
              {a.cancelable && (
                <Button variant='outline' size='sm' onClick={() => handleCancel(a)}>
                  지원 취소
                </Button>
              )}
            </div>
          </li>
        ))}
      </ul>
    </main>
  );
}
