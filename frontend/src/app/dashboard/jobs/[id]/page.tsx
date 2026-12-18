'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { useParams, useRouter } from 'next/navigation';
import { Button, buttonVariants } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { ApplyButton } from '@/components/application/ApplyButton';
import { useMeStore } from '@/stores/me';
import { cn } from '@/lib/utils';
import { api } from '@/lib/api';
import { useBreadcrumbStore } from '@/stores/breadcrumb';

// 백엔드 JobPostingDTO.Response 와 같은 모양
type JobPosting = {
  id: number;
  recruiterId: number; // 공고를 올린 채용담당자 id
  companyName: string;
  title: string;
  jobCategory: string;
  requiredSkills: string;
  minCareerYears: number;
  location: string;
  description: string;
  deadline: string;
  status: 'OPEN' | 'CLOSED';
  open: boolean; // 지금 지원 가능한지 (모집 중 + 마감일 안 지남)
  createdAt: string;
  updatedAt: string;
  applicantCount: number | null;
};

export default function JobPostingDetailPage() {
  const router = useRouter(); // 화면 이동용
  const { id } = useParams<{ id: string }>(); // 주소의 [id] 값
  const me = useMeStore((state) => state.me); // 로그인한 사람 (id, role)
  const [posting, setPosting] = useState<JobPosting | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const setTitle = useBreadcrumbStore((s) => s.setTitle);

  // 처음 열릴 때 불러온다 (기존 그대로)
  useEffect(() => {
    loadPosting();
  }, [id]);

  // 공고를 불러오면 브레드크럼 제목으로 넘긴다 (새로 추가)
  useEffect(() => {
    if (posting) setTitle(`${posting.companyName} - ${posting.title}`);
    return () => setTitle(null);
  }, [posting, setTitle]);
  // 공고 불러오기
  async function loadPosting() {
    setLoading(true);
    setError('');
    try {
      setPosting(await api(`/api/job-postings/${id}`));
    } catch (err) {
      setError(err instanceof Error ? err.message : '공고를 불러오지 못했습니다.');
    } finally {
      setLoading(false);
    }
  }

  // 처음 열릴 때 불러온다
  useEffect(() => {
    loadPosting();
  }, [id]);

  // [마감] 버튼
  async function handleClose() {
    if (!posting) return;
    if (!confirm(`「${posting.title}」 공고를 마감할까요?\n마감하면 다시 수정할 수 없습니다.`))
      return;
    try {
      await api(`/api/job-postings/${posting.id}/close`, { method: 'PATCH' });
      loadPosting(); // 상태 새로고침
    } catch (err) {
      alert(err instanceof Error ? err.message : '마감에 실패했어요');
    }
  }

  // 상태 배지: 마감 / 기간 만료 / 모집 중 (목록 화면과 같은 규칙)
  function statusBadge(p: JobPosting) {
    if (p.status === 'CLOSED') return <Badge variant='secondary'>마감</Badge>;
    if (!p.open) return <Badge variant='outline'>기간 만료</Badge>;
    return <Badge>모집 중</Badge>;
  }

  if (loading) {
    return <p className='py-10 text-center text-sm text-muted-foreground'>불러오는 중...</p>;
  }

  // 누가 보고 있는지에 따라 버튼을 다르게 보여 준다
  const isOwner = me?.role === 'RECRUITER' && me.id === posting?.recruiterId; // 내 공고
  const isSeeker = me?.role === 'SEEKER'; // 구직자

  return (
    <main className='mx-auto w-full max-w-2xl px-4 py-10'>
      {/* 이전 화면으로 */}
      <Button variant='ghost' size='sm' className='mb-4 -ml-2' onClick={() => router.back()}>
        ← 목록으로
      </Button>

      {error && <p className='rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600'>{error}</p>}

      {posting && (
        <>
          {/* 제목 + 상태 + 버튼 */}
          <div className='mb-8 flex items-start justify-between gap-4'>
            <div>
              <div className='mb-2'>{statusBadge(posting)}</div>
              <h1 className='text-2xl font-semibold'>{posting.title}</h1>
              <p className='text-sm text-gray-500'>{posting.companyName}</p>
            </div>

            {/* 채용담당자 본인: 지원자 보기 · 인재 추천 받기 (마감된 공고도 볼 수 있음) */}
            {isOwner && (
              <div className='flex shrink-0 flex-col items-end gap-2'>
                <div className='flex gap-2'>
                  <Link
                    href={`/dashboard/recruiter/jobs/${posting.id}/applicants`}
                    className={cn(buttonVariants({ size: 'sm' }))}
                  >
                    지원자 보기 · {posting.applicantCount ?? 0}명
                  </Link>
                  <Link
                    href={`/dashboard/recruiter/candidates?jobPostingId=${posting.id}`}
                    className={cn(buttonVariants({ variant: 'secondary', size: 'sm' }))}
                  >
                    인재 추천 받기
                  </Link>
                </div>

                {/* 모집 중일 때만: 수정 · 마감 (백엔드도 403 / 409 로 막음) */}
                {posting.status === 'OPEN' && (
                  <div className='flex gap-2'>
                    <Link
                      href={`/dashboard/recruiter/jobs/${posting.id}/edit`}
                      className={cn(buttonVariants({ variant: 'outline', size: 'sm' }))}
                    >
                      수정
                    </Link>
                    <Button variant='outline' size='sm' onClick={handleClose}>
                      마감
                    </Button>
                  </div>
                )}
              </div>
            )}

            {/* 구직자 + 지원 가능: 지원하기 */}
            {isSeeker && posting.open && (
              <div className='shrink-0'>
                <ApplyButton jobPostingId={posting.id} />
              </div>
            )}
          </div>

          {/* 요약 정보 */}
          <dl className='mb-8 grid grid-cols-2 gap-4 rounded-lg border p-4 text-sm'>
            <div>
              <dt className='text-gray-500'>직무</dt>
              <dd className='font-medium'>{posting.jobCategory}</dd>
            </div>
            <div>
              <dt className='text-gray-500'>근무 지역</dt>
              <dd className='font-medium'>{posting.location}</dd>
            </div>
            <div>
              <dt className='text-gray-500'>최소 경력</dt>
              <dd className='font-medium'>
                {posting.minCareerYears === 0 ? '신입' : `${posting.minCareerYears}년 이상`}
              </dd>
            </div>
            <div>
              <dt className='text-gray-500'>마감일</dt>
              <dd className='font-medium'>{posting.deadline}</dd>
            </div>
          </dl>

          {/* 요구 기술: 쉼표로 나눠서 배지로 */}
          <h2 className='mb-2 text-sm font-medium'>요구 기술</h2>
          <div className='mb-8 flex flex-wrap gap-2'>
            {posting.requiredSkills.split(',').map((skill) => (
              <Badge key={skill} variant='outline'>
                {skill.trim()}
              </Badge>
            ))}
          </div>

          {/* 상세 설명: 줄바꿈 그대로 보여 준다 */}
          <h2 className='mb-2 text-sm font-medium'>상세 설명</h2>
          <p className='whitespace-pre-line rounded-lg border p-4 text-sm leading-relaxed'>
            {posting.description}
          </p>
        </>
      )}
    </main>
  );
}
