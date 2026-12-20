'use client';

import { useCallback, useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import {
  type ApplicantPage,
  type ApplicantStatus,
  changeApplicantStatus,
  getApplicants
} from '@/lib/applicant-api';
import NextLink from 'next/link';
import { toast } from 'sonner';
import router from 'next/router';

const STATUS_LABEL: Record<ApplicantStatus, string> = {
  APPLIED: '지원완료',
  PASSED: '서류합격',
  REJECTED: '불합격'
};

const STATUS_VARIANT: Record<ApplicantStatus, 'secondary' | 'default' | 'destructive'> = {
  APPLIED: 'secondary',
  PASSED: 'default',
  REJECTED: 'destructive'
};

export default function ApplicantsPage() {
  const { id } = useParams<{ id: string }>();
  const router = useRouter();
  const postingId = Number(id);

  const [data, setData] = useState<ApplicantPage | null>(null);
  const [page, setPage] = useState(0);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    try {
      setError('');
      setData(await getApplicants(postingId, page));
    } catch (e) {
      const msg = e instanceof Error ? e.message : '목록을 불러오지 못했어요';
      if (msg.includes('접근 권한')) {
        toast.error('접근 권한이 없습니다.');
        router.replace('/dashboard');
        return;
      }
      setError(msg);
    }
  }, [postingId, page, router]);

  useEffect(() => {
    load();
  }, [load]);

  async function handleChange(applicationId: number, status: 'PASSED' | 'REJECTED') {
    try {
      await changeApplicantStatus(applicationId, status);
      await load(); // 바뀐 상태를 다시 불러와서 화면 갱신
    } catch (e) {
      setError(e instanceof Error ? e.message : '상태를 바꾸지 못했어요');
    }
  }

  if (error) return <p className='text-destructive p-6'>{error}</p>;
  if (!data) return <p className='text-muted-foreground p-6'>불러오는 중...</p>;

  return (
    <div className='space-y-4 p-6'>
      <h1 className='text-2xl font-bold'>지원자 관리 ({data.totalElements}명)</h1>

      {data.content.length === 0 ? (
        <p className='text-muted-foreground'>아직 지원자가 없어요.</p>
      ) : (
        <table className='w-full text-left text-sm'>
          <thead className='border-b'>
            <tr>
              <th className='py-2'>이름</th>
              <th>이력서 제목</th>
              <th>지원일</th>
              <th>상태</th>
              <th>결과 처리</th>
            </tr>
          </thead>
          <tbody>
            {data.content.map((a) => (
              <tr key={a.applicationId} className='border-b'>
                <td className='py-2'>
                  <NextLink
                    href={`/dashboard/recruiter/applications/${a.applicationId}`}
                    className='font-medium hover:underline'
                  >
                    {a.applicantName}
                  </NextLink>
                </td>
                <td>{a.resumeTitle}</td>
                <td>{a.appliedAt.slice(0, 10)}</td>
                <td>
                  <Badge variant={STATUS_VARIANT[a.status]}>{STATUS_LABEL[a.status]}</Badge>
                </td>
                <td className='space-x-2'>
                  {a.status === 'APPLIED' && (
                    <>
                      <Button size='sm' onClick={() => handleChange(a.applicationId, 'PASSED')}>
                        서류합격
                      </Button>
                      <Button
                        size='sm'
                        variant='destructive'
                        onClick={() => handleChange(a.applicationId, 'REJECTED')}
                      >
                        불합격
                      </Button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <div className='flex items-center gap-2'>
        <Button variant='outline' size='sm' disabled={data.first} onClick={() => setPage(page - 1)}>
          이전
        </Button>
        <span className='text-sm'>
          {data.number + 1} / {Math.max(data.totalPages, 1)}
        </span>
        <Button variant='outline' size='sm' disabled={data.last} onClick={() => setPage(page + 1)}>
          다음
        </Button>
      </div>
    </div>
  );
}
