'use client';

import { useParams, useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';
import { ResumeView } from '@/components/resume/ResumeView';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { getPublicResume, type PublicResume } from '@/lib/resume-api';

// 공개 이력서 보기 (채용담당자용) - 구직자가 공개로 둔 최신 이력서
// 이력서 검색·인재 추천에서 /dashboard/resumes/{이력서id} 로 연결
export default function PublicResumePage() {
  const { resumeId } = useParams<{ resumeId: string }>();
  const router = useRouter();
  const [data, setData] = useState<PublicResume | null>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    getPublicResume(Number(resumeId))
      .then(setData)
      .catch((e) => setError(e instanceof Error ? e.message : '불러오기 실패'));
  }, [resumeId]);

  return (
    <main className='mx-auto w-full max-w-3xl px-6 py-10'>
      <Button
        variant='link'
        className='h-auto px-0 text-muted-foreground'
        onClick={() => router.back()}
      >
        ‹ 뒤로
      </Button>
      {error && <p className='mt-4 text-destructive'>{error}</p>}
      {!error && !data && <p className='mt-4 text-muted-foreground'>불러오는 중...</p>}
      {data && (
        <>
          <h1 className='mt-2 mb-6 text-2xl font-bold'>{data.ownerName}님의 이력서</h1>
          <ResumeView resume={data.resume} badge={<Badge variant='secondary'>최신 이력서</Badge>} />
        </>
      )}
    </main>
  );
}
