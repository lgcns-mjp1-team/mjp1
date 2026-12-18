'use client';

import Link from 'next/link';
import { useEffect, useState } from 'react';
import { Badge } from '@/components/ui/badge';
import { buttonVariants } from '@/components/ui/button';
import {
  Card,
  CardAction,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle
} from '@/components/ui/card';
import { Progress } from '@/components/ui/progress';
import { getMyApplications, type Application, type ApplicationStatus } from '@/lib/application-api';
import { getMyResume, type Resume } from '@/lib/resume-api';
import { useMeStore } from '@/stores/me';

// 상태별 배지 색 (내 지원 현황 화면과 같게)
const statusVariant: Record<ApplicationStatus, 'secondary' | 'default' | 'destructive'> = {
  APPLIED: 'secondary',
  PASSED: 'default',
  REJECTED: 'destructive'
};

// 이력서를 얼마나 채웠는지 (10개 항목 중 몇 개)
function filledCount(r: Resume) {
  const checks = [
    r.desiredJob,
    r.desiredLocation,
    r.skills,
    r.portfolioUrl,
    r.coverLetter,
    r.educations.length > 0,
    r.careerType === 'NEW' || r.careers.length > 0, // 신입이면 경력은 채운 것으로 본다
    r.certificates.length > 0,
    r.activities.length > 0,
    r.employmentType
  ];
  return checks.filter(Boolean).length;
}

// 구직자 마이페이지: 내 이력서 요약 + 지원 현황 요약
export default function MyPage() {
  const me = useMeStore((s) => s.me);
  const [resume, setResume] = useState<Resume | null>(null);
  const [applications, setApplications] = useState<Application[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // 이력서와 지원 목록을 동시에 불러온다
  useEffect(() => {
    Promise.all([getMyResume(), getMyApplications()])
      .then(([r, list]) => {
        setResume(r);
        setApplications(list);
      })
      .catch((e) => setError(e instanceof Error ? e.message : '불러오기 실패'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <main className='mx-auto w-full max-w-5xl px-6 py-10 text-muted-foreground'>
        불러오는 중...
      </main>
    );
  }

  const count = (s: ApplicationStatus) => applications.filter((a) => a.status === s).length;
  const recent = applications.slice(0, 3); // 서버가 최근 지원순으로 준다
  const filled = resume ? filledCount(resume) : 0;

  return (
    <main className='mx-auto flex w-full max-w-5xl flex-col gap-4 px-6 py-10'>
      <div>
        <h1 className='text-2xl font-bold'>마이페이지</h1>
        <p className='text-sm text-muted-foreground'>
          {me?.name ? `${me.name}님, ` : ''}내 이력서와 지원 현황을 한눈에 확인하세요.
        </p>
      </div>

      {error && <p className='text-sm text-destructive'>{error}</p>}

      {/* 요약 카드 4개 */}
      <div className='grid gap-4 sm:grid-cols-2 lg:grid-cols-4'>
        <SummaryCard
          label='내 이력서'
          value={resume ? '작성 완료' : '미작성'}
          hint={resume ? `최근 수정 ${resume.updatedAt.slice(0, 10)}` : '이력서를 먼저 등록하세요'}
        />
        <SummaryCard
          label='전체 지원'
          value={`${applications.length}건`}
          hint='지금까지 지원한 공고'
        />
        <SummaryCard
          label='진행 중'
          value={`${count('APPLIED')}건`}
          hint='결과 대기 중 (취소 가능)'
        />
        <SummaryCard
          label='결과'
          value={`${count('PASSED')} / ${count('REJECTED')}`}
          hint={`서류합격 ${count('PASSED')} · 불합격 ${count('REJECTED')}`}
        />
      </div>

      <div className='grid gap-4 lg:grid-cols-3'>
        {/* 내 이력서 */}
        <Card>
          <CardHeader>
            <CardTitle>내 이력서</CardTitle>
          </CardHeader>
          <CardContent className='flex flex-col gap-3'>
            {resume ? (
              <>
                <div>
                  <p className='font-medium'>{resume.title}</p>
                  <p className='text-sm text-muted-foreground'>
                    {[
                      resume.desiredJob,
                      resume.desiredLocation,
                      resume.careerType === 'NEW' ? '신입' : `경력 ${resume.careerYears ?? 0}년`
                    ]
                      .filter(Boolean)
                      .join(' · ')}
                  </p>
                </div>
                <div className='flex flex-col gap-1'>
                  <p className='text-xs text-muted-foreground'>항목 채움 {filled} / 10</p>
                  <Progress value={filled * 10} />
                </div>
                <div className='flex gap-2'>
                  <Link
                    href='/dashboard/resume'
                    className={buttonVariants({ variant: 'outline', size: 'sm' })}
                  >
                    이력서 보기
                  </Link>
                  <Link href='/dashboard/resume/edit' className={buttonVariants({ size: 'sm' })}>
                    수정하기
                  </Link>
                </div>
              </>
            ) : (
              <>
                <p className='text-sm text-muted-foreground'>
                  아직 등록된 이력서가 없어요. 이력서가 있어야 공고에 지원할 수 있어요.
                </p>
                <Link href='/dashboard/resume/edit' className={buttonVariants({ size: 'sm' })}>
                  이력서 작성하기
                </Link>
              </>
            )}
          </CardContent>
        </Card>

        {/* 최근 지원 */}
        <Card className='lg:col-span-2'>
          <CardHeader>
            <CardTitle>최근 지원</CardTitle>
            <CardAction>
              <Link href='/dashboard/applications' className='text-sm hover:underline'>
                전체 보기 ›
              </Link>
            </CardAction>
          </CardHeader>
          <CardContent>
            {recent.length === 0 ? (
              <p className='text-sm text-muted-foreground'>아직 지원한 공고가 없어요.</p>
            ) : (
              <ul className='flex flex-col divide-y'>
                {recent.map((a) => (
                  <li
                    key={a.applicationId}
                    className='flex items-center justify-between gap-4 py-3'
                  >
                    <div className='min-w-0'>
                      <Link
                        href={`/dashboard/applications/${a.applicationId}`}
                        className='font-medium hover:underline'
                      >
                        {a.companyName}
                      </Link>
                      <p className='truncate text-sm text-muted-foreground'>{a.jobTitle}</p>
                    </div>
                    <div className='flex shrink-0 items-center gap-3 text-sm text-muted-foreground'>
                      <span>지원 {a.appliedAt.slice(5, 10).replace('-', '/')}</span>
                      <span>마감 {a.deadline.slice(5, 10).replace('-', '/')}</span>
                      <Badge variant={statusVariant[a.status]}>{a.statusLabel}</Badge>
                    </div>
                  </li>
                ))}
              </ul>
            )}
          </CardContent>
        </Card>
      </div>

      {/* 바로가기 */}
      <Card>
        <CardContent className='flex flex-wrap items-center justify-between gap-4'>
          <div>
            <p className='font-medium'>새 공고를 찾아보세요</p>
            <p className='text-sm text-muted-foreground'>
              공고 목록에서 지원하거나, 챗봇에게 나에게 맞는 공고를 물어볼 수 있어요.
            </p>
          </div>
          <div className='flex gap-2'>
            <Link
              href='/dashboard/overview'
              className={buttonVariants({ variant: 'outline', size: 'sm' })}
            >
              공고 목록
            </Link>
            <Link href='/dashboard/chat' className={buttonVariants({ size: 'sm' })}>
              챗봇에게 묻기
            </Link>
          </div>
        </CardContent>
      </Card>
    </main>
  );
}

// 위쪽 요약 카드 하나
function SummaryCard({ label, value, hint }: { label: string; value: string; hint: string }) {
  return (
    <Card>
      <CardHeader>
        <CardDescription>{label}</CardDescription>
        <CardTitle className='text-2xl'>{value}</CardTitle>
      </CardHeader>
      <CardContent className='text-xs text-muted-foreground'>{hint}</CardContent>
    </Card>
  );
}
