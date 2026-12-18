'use client';

import { useCallback, useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { fetchResumeSearch, type PageResponse, type ResumeSummaryResponse } from '@/lib/search-api';

function getAccessToken(): string | undefined {
  if (typeof window === 'undefined') return undefined;
  return localStorage.getItem('accessToken') ?? undefined;
}

function getRoleFromToken(token?: string): string | null {
  try {
    const raw =
      token ?? (typeof window !== 'undefined' ? localStorage.getItem('accessToken') : null);
    if (!raw) return null;
    const payload = raw.split('.')[1];
    if (!payload) return null;
    const decoded = JSON.parse(atob(payload.replace(/-/g, '+').replace(/_/g, '/')));
    const rawRole = decoded?.role ?? decoded?.authorities?.[0] ?? null;
    return typeof rawRole === 'string' ? rawRole.toUpperCase() : null;
  } catch {
    return null;
  }
}

function formatResumeCareer(careerYears: number | null | undefined): string {
  if (careerYears === null || careerYears === undefined) return '미기재';
  if (careerYears === 0) return '신입';
  return `${careerYears}년 이상`;
}

export default function ResumesPage() {
  const router = useRouter();
  const [allowed, setAllowed] = useState<boolean | null>(null);
  const [accessToken, setAccessToken] = useState<string | undefined>(undefined);

  const [keyword, setKeyword] = useState('');
  const [skill, setSkill] = useState('');
  const [careerFilter, setCareerFilter] = useState('');
  const [page, setPage] = useState(0);
  const size = 10;

  const [resumePage, setResumePage] = useState<PageResponse<ResumeSummaryResponse> | null>(null);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const executeSearch = useCallback(
    async (targetPage: number, token?: string) => {
      const parsedCareer =
        careerFilter.trim() !== '' && !Number.isNaN(Number(careerFilter))
          ? Math.max(0, Number(careerFilter))
          : undefined;

      const data = await fetchResumeSearch(
        {
          keyword: keyword || undefined,
          skill: skill || undefined,
          minCareer: parsedCareer,
          page: targetPage,
          size
        },
        token
      );
      setResumePage(data);
    },
    [keyword, skill, careerFilter, size]
  );

  useEffect(() => {
    const token = getAccessToken();
    setAccessToken(token);

    const role = getRoleFromToken(token);
    const isRecruiter = role === 'RECRUITER' || role === 'ROLE_RECRUITER';
    setAllowed(isRecruiter);

    if (!isRecruiter) {
      router.replace('/dashboard/search');
      return;
    }

    let active = true;
    fetchResumeSearch({ page: 0, size: 10 }, token)
      .then((data) => {
        if (active) setResumePage(data);
      })
      .catch((err: unknown) => {
        if (active) {
          setErrorMsg(err instanceof Error ? err.message : '검색 중 오류가 발생했습니다.');
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [router]);

  const triggerSearch = async (targetPage: number) => {
    setLoading(true);
    setErrorMsg(null);
    try {
      await executeSearch(targetPage, accessToken);
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : '검색 중 오류가 발생했습니다.');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    void triggerSearch(0);
  };

  const handlePageChange = (nextPage: number) => {
    setPage(nextPage);
    void triggerSearch(nextPage);
  };

  if (allowed === null) {
    return <div className='p-6 text-sm text-muted-foreground'>권한 확인 중...</div>;
  }

  if (!allowed) {
    return null;
  }

  return (
    <div className='space-y-6 p-6'>
      <div className='flex flex-wrap items-center justify-between gap-3'>
        <h1 className='text-2xl font-bold tracking-tight'>공개 이력서 검색</h1>
      </div>

      <form
        onSubmit={handleSubmit}
        className='grid grid-cols-1 gap-3 rounded-lg border p-4 md:grid-cols-4'
      >
        <Input
          placeholder='키워드 (제목, 이름 등)'
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <Input
          placeholder='기술스택 (예: Java, Spring)'
          value={skill}
          onChange={(e) => setSkill(e.target.value)}
        />
        <Input
          type='number'
          min={0}
          placeholder='최소 경력 (년)'
          value={careerFilter}
          onChange={(e) => setCareerFilter(e.target.value)}
        />
        <Button type='submit' disabled={loading}>
          {loading ? '검색 중...' : '검색'}
        </Button>
      </form>

      {errorMsg && (
        <div className='rounded-md border border-destructive/50 bg-destructive/10 p-3 text-sm text-destructive'>
          {errorMsg}
        </div>
      )}

      {resumePage && (
        <div className='space-y-3'>
          {(resumePage.content ?? []).length === 0 ? (
            <Card>
              <CardContent className='py-10 text-center text-muted-foreground'>
                조건에 맞는 공개 이력서가 없습니다.
              </CardContent>
            </Card>
          ) : (
            (resumePage.content ?? []).map((resume) => (
              <Link key={resume.id} href={`/dashboard/resumes/${resume.id}`} className='block'>
                <Card className='transition-colors hover:bg-muted/50'>
                  <CardHeader className='pb-2'>
                    <div className='flex items-center justify-between gap-2'>
                      <CardTitle className='text-lg'>{resume.title}</CardTitle>
                      <span className='text-sm text-muted-foreground'>{resume.candidateName}</span>
                    </div>
                  </CardHeader>
                  <CardContent className='space-y-2 text-sm'>
                    <div className='flex flex-wrap gap-2 text-muted-foreground'>
                      {resume.location && (
                        <>
                          <span>지역: {resume.location}</span>
                          <span>·</span>
                        </>
                      )}
                      <span>경력: {formatResumeCareer(resume.careerYears)}</span>
                    </div>
                    <div className='flex flex-wrap gap-1.5'>
                      {resume.skills?.map((s) => (
                        <Badge key={s} variant='secondary'>
                          {s}
                        </Badge>
                      ))}
                    </div>
                  </CardContent>
                </Card>
              </Link>
            ))
          )}
        </div>
      )}

      {resumePage && resumePage.totalPages > 0 && (
        <div className='flex items-center justify-between pt-2'>
          <span className='text-sm text-muted-foreground'>
            총 {resumePage.totalElements}건 · {page + 1} / {resumePage.totalPages} 페이지
          </span>
          <div className='flex gap-2'>
            <Button
              type='button'
              variant='outline'
              disabled={resumePage.first || loading}
              onClick={() => handlePageChange(Math.max(0, page - 1))}
            >
              이전
            </Button>
            <Button
              type='button'
              variant='outline'
              disabled={resumePage.last || loading}
              onClick={() => handlePageChange(page + 1)}
            >
              다음
            </Button>
          </div>
        </div>
      )}
    </div>
  );
}
