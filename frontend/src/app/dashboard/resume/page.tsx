'use client';

import Link from 'next/link';
import { useEffect, useState } from 'react';
import { Badge } from '@/components/ui/badge';
import { Button, buttonVariants } from '@/components/ui/button';
import { deleteMyResume, getMyResume, type Resume } from '@/lib/resume-api';

// 내 이력서 보기 (없으면 작성 안내) - 사람인 이력서 보기 화면처럼 항목별로 보여준다
export default function MyResumePage() {
  const [resume, setResume] = useState<Resume | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getMyResume()
      .then(setResume)
      .catch((e) => setError(e instanceof Error ? e.message : '불러오기 실패'))
      .finally(() => setLoading(false));
  }, []);

  async function handleDelete() {
    if (!confirm('이력서를 삭제할까요? 삭제하면 되돌릴 수 없습니다.')) return;
    try {
      await deleteMyResume();
      setResume(null);
    } catch (e) {
      alert(e instanceof Error ? e.message : '삭제하지 못했습니다');
    }
  }

  if (loading)
    return (
      <Container>
        <p className='text-muted-foreground'>불러오는 중...</p>
      </Container>
    );
  if (error)
    return (
      <Container>
        <p className='text-destructive'>{error}</p>
      </Container>
    );

  if (!resume) {
    return (
      <Container>
        <div className='flex flex-col items-center gap-4 rounded-xl border border-dashed p-12 text-center'>
          <p className='text-lg font-medium'>아직 등록된 이력서가 없어요</p>
          <p className='text-sm text-muted-foreground'>
            이력서를 등록하면 AI가 맞는 공고를 추천해 드려요.
          </p>
          <Link href='/dashboard/resume/edit' className={buttonVariants({ size: 'lg' })}>
            이력서 작성하기
          </Link>
        </div>
      </Container>
    );
  }

  return (
    <Container>
      {/* 제목 */}
      <div className='flex items-start justify-between gap-4'>
        <div>
          <h2 className='text-xl font-semibold'>{resume.title}</h2>
          <p className='mt-1 text-sm text-muted-foreground'>
            {resume.careerType === 'NEW' ? '신입' : `경력 ${totalCareer(resume)}`} · 최근 수정{' '}
            {resume.updatedAt.replace('T', ' ').slice(0, 16)}
          </p>
        </div>
        <Badge variant={resume.isPublic ? 'default' : 'secondary'} className='shrink-0'>
          {resume.isPublic ? '공개' : '비공개'}
        </Badge>
      </div>

      <Block title='희망 근무 조건'>
        <dl className='grid gap-3 sm:grid-cols-2'>
          <Item label='희망 직무'>{resume.desiredJob}</Item>
          <Item label='근무지역'>{resume.desiredLocation || '-'}</Item>
          <Item label='고용 형태'>{resume.employmentType || '-'}</Item>
          <Item label='희망 연봉'>{resume.desiredSalary || '-'}</Item>
        </dl>
      </Block>

      <Block title='학력' empty={resume.educations.length === 0}>
        {resume.educations.map((e, i) => (
          <Row key={i} period={period(e.startDate, e.endDate)}>
            <p className='font-medium'>
              {e.schoolName} <span className='text-sm text-muted-foreground'>{e.schoolType}</span>
            </p>
            <p className='text-sm text-muted-foreground'>
              {[e.major, e.graduationStatus, e.gpa && `학점 ${e.gpa}`].filter(Boolean).join(' · ')}
            </p>
          </Row>
        ))}
      </Block>

      <Block title='경력' empty={resume.careers.length === 0}>
        {resume.careers.map((c, i) => (
          <Row key={i} period={period(c.startDate, c.currentlyEmployed ? '재직중' : c.endDate)}>
            <p className='font-medium'>
              {c.companyName}{' '}
              <span className='text-sm text-muted-foreground'>
                {[c.department, c.position].filter(Boolean).join(' · ')}
              </span>
            </p>
            {c.duties && (
              <p className='text-sm whitespace-pre-wrap text-muted-foreground'>{c.duties}</p>
            )}
          </Row>
        ))}
      </Block>

      <Block title='자격증 · 어학' empty={resume.certificates.length === 0}>
        {resume.certificates.map((c, i) => (
          <Row key={i} period={c.acquiredDate ? dot(c.acquiredDate) : ''}>
            <p className='font-medium'>
              {c.name} {c.score && <span className='text-sm text-muted-foreground'>{c.score}</span>}
            </p>
            {c.issuer && <p className='text-sm text-muted-foreground'>{c.issuer}</p>}
          </Row>
        ))}
      </Block>

      <Block title='인턴 · 대외활동 · 교육이수' empty={resume.activities.length === 0}>
        {resume.activities.map((a, i) => (
          <Row key={i} period={period(a.startDate, a.endDate)}>
            <p className='font-medium'>
              {a.name} <span className='text-sm text-muted-foreground'>{a.activityType}</span>
            </p>
            {a.description && (
              <p className='text-sm whitespace-pre-wrap text-muted-foreground'>{a.description}</p>
            )}
          </Row>
        ))}
      </Block>

      <Block title='스킬 · 포트폴리오'>
        <div className='flex flex-wrap gap-1.5'>
          {resume.skills
            .split(',')
            .map((s) => s.trim())
            .filter(Boolean)
            .map((s) => (
              <Badge key={s} variant='secondary'>
                {s}
              </Badge>
            ))}
        </div>
        {resume.portfolioUrl && (
          <a
            href={resume.portfolioUrl}
            target='_blank'
            rel='noreferrer'
            className='mt-2 block text-sm text-primary underline'
          >
            {resume.portfolioUrl}
          </a>
        )}
      </Block>

      <Block title='자기소개서'>
        <p className='leading-7 whitespace-pre-wrap'>{resume.coverLetter}</p>
      </Block>

      <div className='mt-8 flex gap-2'>
        <Link href='/dashboard/resume/edit' className={buttonVariants()}>
          수정하기
        </Link>
        <Button variant='destructive' onClick={handleDelete}>
          삭제
        </Button>
      </div>
    </Container>
  );
}

// "2024-02" → "2024.02"
function dot(ym: string) {
  return ym.replace('-', '.');
}

function period(start: string | null, end: string | null) {
  if (!start && !end) return '';
  return `${start ? dot(start) : ''} ~ ${end ? (end === '재직중' ? end : dot(end)) : ''}`;
}

// "2024-02" → 2024*12+2 (개월 수로 바꿔서 빼기 쉽게)
function toMonths(ym: string) {
  const [y, m] = ym.split('-').map(Number);
  return y * 12 + m;
}

// 경력 기간 합계 (재직중이면 이번 달까지)
function totalCareer(r: Resume) {
  const now = new Date();
  const thisMonth = now.getFullYear() * 12 + now.getMonth() + 1;
  const months = r.careers.reduce((sum, c) => {
    if (!c.startDate) return sum;
    const end = c.currentlyEmployed || !c.endDate ? thisMonth : toMonths(c.endDate);
    return sum + Math.max(0, end - toMonths(c.startDate) + 1);
  }, 0);
  const y = Math.floor(months / 12);
  const m = months % 12;
  return [y && `${y}년`, m && `${m}개월`].filter(Boolean).join(' ') || '';
}

function Container({ children }: { children: React.ReactNode }) {
  return (
    <main className='mx-auto w-full max-w-3xl px-6 py-10'>
      <Link href='/dashboard/mypage' className='text-sm text-muted-foreground hover:underline'>
        ‹ 마이페이지
      </Link>
      <h1 className='mt-2 mb-6 text-2xl font-bold'>내 이력서</h1>
      {children}
    </main>
  );
}

function Block({
  title,
  empty,
  children
}: {
  title: string;
  empty?: boolean;
  children: React.ReactNode;
}) {
  return (
    <section className='mt-8 border-t pt-5'>
      <h3 className='mb-3 font-semibold'>{title}</h3>
      {empty ? <p className='text-sm text-muted-foreground'>등록된 내용이 없어요.</p> : children}
    </section>
  );
}

function Row({ period, children }: { period: string; children: React.ReactNode }) {
  return (
    <div className='mb-3 grid gap-1 sm:grid-cols-[140px_1fr]'>
      <p className='text-sm text-muted-foreground'>{period}</p>
      <div className='flex flex-col gap-0.5'>{children}</div>
    </div>
  );
}

function Item({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <div>
      <dt className='text-sm text-muted-foreground'>{label}</dt>
      <dd className='mt-0.5'>{children}</dd>
    </div>
  );
}
