'use client';

import Link from 'next/link';
import { useParams, useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';
import { ResumeView } from '@/components/resume/ResumeView';
import { Badge } from '@/components/ui/badge';
import { getApplicantResume, type ApplicantResume } from '@/lib/application-api';
import { toast } from 'sonner';

// 지원자 이력서 보기 (채용담당자용) - 지원할 때 제출한 이력서 그대로
// 지원자 관리에서 /dashboard/recruiter/applications/{지원id} 로 연결
export default function ApplicantResumePage() {
  const { applicationId } = useParams<{ applicationId: string }>();
  const [data, setData] = useState<ApplicantResume | null>(null);
  const router = useRouter();
  const [error, setError] = useState('');

  useEffect(() => {
    getApplicantResume(Number(applicationId))
      .then(setData)
      .catch((e) => {
        const msg = e instanceof Error ? e.message : '불러오기 실패';
        if (msg.includes('접근 권한')) {
          toast.error('접근 권한이 없습니다.');
          router.replace('/dashboard');
          return;
        }
        setError(msg);
      });
  }, [applicationId]);

  if (error) return <main className='mx-auto max-w-3xl px-6 py-10 text-destructive'>{error}</main>;
  if (!data) return <main className='mx-auto max-w-3xl px-6 py-10'>불러오는 중...</main>;

  return (
    <main className='mx-auto w-full max-w-3xl px-6 py-10'>
      <Link
        href='/dashboard/recruiter/applicants'
        className='text-sm text-muted-foreground hover:underline'
      >
        ‹ 지원자 목록
      </Link>

      {/* 어떤 공고에 언제 지원했는지 */}
      <section className='mt-2 mb-6'>
        <div className='flex items-center gap-2'>
          <h1 className='text-2xl font-bold'>{data.applicantName}님의 지원 이력서</h1>
          <Badge variant='secondary'>{data.statusLabel}</Badge>
        </div>
        <p className='mt-1 text-sm text-muted-foreground'>
          {data.jobTitle} · 지원일 {data.appliedAt.slice(0, 10)} · 지원 이후에 수정된 내용은
          반영되지 않아요
        </p>
      </section>

      <ResumeView resume={data.resume} badge={<Badge variant='outline'>지원 당시 이력서</Badge>} />
    </main>
  );
}
