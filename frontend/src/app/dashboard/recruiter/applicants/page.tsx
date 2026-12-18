'use client';

import Link from 'next/link';
import { useEffect, useState } from 'react';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow
} from '@/components/ui/table';
import {
  getReceivedApplications,
  type ApplicationStatus,
  type ReceivedPage
} from '@/lib/received-api';

// 상태 필터 버튼 (값이 '' 이면 전체)
const filters: { label: string; value: ApplicationStatus | '' }[] = [
  { label: '전체', value: '' },
  { label: '지원완료', value: 'APPLIED' },
  { label: '서류합격', value: 'PASSED' },
  { label: '불합격', value: 'REJECTED' }
];

// 상태별 배지 모양
function statusVariant(status: ApplicationStatus) {
  if (status === 'PASSED') return 'default' as const;
  if (status === 'REJECTED') return 'destructive' as const;
  return 'secondary' as const;
}

// 전체 지원자 (내 모든 공고) - 사이드바 "지원자 관리"
export default function ReceivedApplicantsPage() {
  const [status, setStatus] = useState<ApplicationStatus | ''>('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState<ReceivedPage | null>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    setError('');
    getReceivedApplications(status, page)
      .then(setData)
      .catch((e) => setError(e instanceof Error ? e.message : '불러오기 실패'));
  }, [status, page]);

  const changeStatus = (next: ApplicationStatus | '') => {
    setStatus(next);
    setPage(0); // 필터를 바꾸면 첫 페이지부터
  };

  return (
    <main className='mx-auto w-full max-w-5xl px-6 py-10'>
      <h1 className='text-2xl font-bold'>지원자 관리</h1>
      <p className='mt-1 text-sm text-muted-foreground'>내 모든 공고에 들어온 지원자예요.</p>

      <div className='mt-6 flex gap-2'>
        {filters.map((f) => (
          <Button
            key={f.label}
            size='sm'
            variant={status === f.value ? 'default' : 'outline'}
            onClick={() => changeStatus(f.value)}
          >
            {f.label}
          </Button>
        ))}
      </div>

      {error && <p className='mt-4 text-destructive'>{error}</p>}
      {!error && !data && <p className='mt-4 text-muted-foreground'>불러오는 중...</p>}

      {data && (
        <>
          <Table className='mt-4'>
            <TableHeader>
              <TableRow>
                <TableHead>지원자</TableHead>
                <TableHead>지원한 공고</TableHead>
                <TableHead>이력서</TableHead>
                <TableHead>지원일</TableHead>
                <TableHead>상태</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {data.content.length === 0 && (
                <TableRow>
                  <TableCell colSpan={5} className='py-10 text-center text-muted-foreground'>
                    지원자가 없어요.
                  </TableCell>
                </TableRow>
              )}
              {data.content.map((a) => (
                <TableRow key={a.applicationId}>
                  <TableCell>
                    {/* 누르면 지원 당시 이력서 보기 (도경님 화면) */}
                    <Link
                      href={`/dashboard/recruiter/applications/${a.applicationId}`}
                      className='font-medium hover:underline'
                    >
                      {a.applicantName}
                    </Link>
                  </TableCell>
                  <TableCell>
                    <Link href={`/dashboard/jobs/${a.jobPostingId}`} className='hover:underline'>
                      {a.jobTitle}
                    </Link>
                  </TableCell>
                  <TableCell>{a.resumeTitle}</TableCell>
                  <TableCell>{a.appliedAt.slice(0, 10)}</TableCell>
                  <TableCell>
                    <Badge variant={statusVariant(a.status)}>{a.statusLabel}</Badge>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>

          {data.totalPages > 0 && (
            <div className='mt-4 flex items-center justify-between'>
              <span className='text-sm text-muted-foreground'>
                총 {data.totalElements}명 · {page + 1} / {data.totalPages} 페이지
              </span>
              <div className='flex gap-2'>
                <Button
                  size='sm'
                  variant='outline'
                  disabled={data.first}
                  onClick={() => setPage((p) => Math.max(0, p - 1))}
                >
                  이전
                </Button>
                <Button
                  size='sm'
                  variant='outline'
                  disabled={data.last}
                  onClick={() => setPage((p) => p + 1)}
                >
                  다음
                </Button>
              </div>
            </div>
          )}
        </>
      )}
    </main>
  );
}
