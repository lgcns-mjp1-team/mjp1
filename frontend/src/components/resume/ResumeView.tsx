'use client';

import { Badge } from '@/components/ui/badge';
import type { Resume } from '@/lib/resume-api';

// 이력서 내용 보여 주기 (읽기 전용)
// 내 이력서, 공개 이력서(채용담당자), 지원 당시 이력서 세 화면에서 같이 쓴다
// badge: 제목 오른쪽에 보여 줄 표시 (기본은 공개/비공개)
export function ResumeView({ resume, badge }: { resume: Resume; badge?: React.ReactNode }) {
  return (
    <>
      {/* 제목 */}
      <div className='flex items-start justify-between gap-4'>
        <div>
          <h2 className='text-xl font-semibold'>{resume.title}</h2>
          <p className='mt-1 text-sm text-muted-foreground'>
            {resume.careerType === 'NEW' ? '신입' : `경력 ${totalCareer(resume)}`} · 최근 수정{' '}
            {resume.updatedAt.replace('T', ' ').slice(0, 16)}
          </p>
        </div>
        {badge ?? (
          <Badge variant={resume.isPublic ? 'default' : 'secondary'} className='shrink-0'>
            {resume.isPublic ? '공개' : '비공개'}
          </Badge>
        )}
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
      </Block>{' '}
    </>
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
