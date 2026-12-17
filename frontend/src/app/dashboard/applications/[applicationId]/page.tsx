'use client';

import Link from 'next/link';
import { useParams } from 'next/navigation';
import { useEffect, useState } from 'react';
import { Badge } from '@/components/ui/badge';
import { getMyApplication, type ApplicationDetail } from '@/lib/application-api';

// 지원 상세: 어떤 공고에 언제 지원했는지 + 지원 당시 제출한 이력서
export default function ApplicationDetailPage() {
  const { applicationId } = useParams<{ applicationId: string }>();
  const [detail, setDetail] = useState<ApplicationDetail | null>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    getMyApplication(Number(applicationId))
      .then(setDetail)
      .catch((e) => setError(e instanceof Error ? e.message : '불러오기 실패'));
  }, [applicationId]);

  if (error) return <main className='mx-auto max-w-3xl px-4 py-10 text-destructive'>{error}</main>;
  if (!detail) return <main className='mx-auto max-w-3xl px-4 py-10'>불러오는 중...</main>;

  const { application: a, resume: r } = detail;

  return (
    <main className='mx-auto flex w-full max-w-3xl flex-col gap-6 px-4 py-10'>
      <Link
        href='/dashboard/applications'
        className='text-sm text-muted-foreground hover:underline'
      >
        ← 내 지원 현황
      </Link>

      <section className='rounded-lg border p-5'>
        <div className='flex items-center gap-2'>
          <span className='text-sm text-muted-foreground'>{a.companyName}</span>
          <Badge variant='secondary'>{a.statusLabel}</Badge>
        </div>
        <h1 className='mt-1 text-xl font-semibold'>{a.jobTitle}</h1>
        <p className='mt-1 text-sm text-muted-foreground'>
          {a.location} · 마감 {a.deadline} · 지원일 {a.appliedAt.slice(0, 10)}
        </p>
      </section>

      <section className='rounded-lg border p-5'>
        <h2 className='mb-1 font-semibold'>제출한 이력서 (지원 당시 기준)</h2>
        <p className='mb-4 text-xs text-muted-foreground'>
          지원 뒤에 이력서를 고쳐도 여기 내용은 바뀌지 않습니다.
        </p>
        <dl className='grid grid-cols-[7rem_1fr] gap-y-2 text-sm'>
          <dt className='text-muted-foreground'>제목</dt>
          <dd>{r.title}</dd>
          <dt className='text-muted-foreground'>구분</dt>
          <dd>{r.careerType === 'NEW' ? '신입' : '경력'}</dd>
          <dt className='text-muted-foreground'>희망 직무</dt>
          <dd>{r.desiredJob}</dd>
          <dt className='text-muted-foreground'>기술 스택</dt>
          <dd>{r.skills}</dd>
          <dt className='text-muted-foreground'>학력</dt>
          <dd>
            {r.educations.length === 0
              ? '-'
              : r.educations.map((e) => `${e.schoolName} ${e.major ?? ''}`).join(', ')}
          </dd>
          <dt className='text-muted-foreground'>경력</dt>
          <dd>
            {r.careers.length === 0
              ? '-'
              : r.careers.map((c) => `${c.companyName} ${c.position ?? ''}`).join(', ')}
          </dd>
          <dt className='text-muted-foreground'>자격증·어학</dt>
          <dd>
            {r.certificates.length === 0 ? '-' : r.certificates.map((c) => c.name).join(', ')}
          </dd>
        </dl>
        <h3 className='mt-5 mb-2 text-sm font-medium'>자기소개서</h3>
        <p className='text-sm whitespace-pre-wrap'>{r.coverLetter}</p>
      </section>
    </main>
  );
}
