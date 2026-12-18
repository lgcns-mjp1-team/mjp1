'use client';

import { useCallback, useEffect, useState } from 'react';
import Link from 'next/link';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import {
  fetchJobSearch,
  fetchResumeSearch,
  type JobSummaryResponse,
  type PageResponse,
  type ResumeSummaryResponse
} from '@/lib/search-api';

type SearchTab = 'jobs' | 'resumes';

interface SearchExplorerProps {
  accessToken?: string;
}

function getRoleFromToken(token?: string): string | null {
  try {
    const raw =
      token ?? (typeof window !== 'undefined' ? localStorage.getItem('accessToken') : null);
    if (!raw) return null;
    const payload = raw.split('.')[1];
    if (!payload) return null;
    const decoded = JSON.parse(atob(payload.replace(/-/g, '+').replace(/_/g, '/')));
    return typeof decoded.role === 'string' ? decoded.role.toUpperCase() : null;
  } catch {
    return null;
  }
}

export function SearchExplorer({ accessToken }: SearchExplorerProps) {
  const [role, setRole] = useState<string | null>(null);
  const [tab, setTab] = useState<SearchTab>('jobs');
  const [keyword, setKeyword] = useState('');
  const [skill, setSkill] = useState('');
  const [location, setLocation] = useState('');
  const [careerFilter, setCareerFilter] = useState('');
  const [page, setPage] = useState(0);
  const size = 10;

  const [jobPage, setJobPage] = useState<PageResponse<JobSummaryResponse> | null>(null);
  const [resumePage, setResumePage] = useState<PageResponse<ResumeSummaryResponse> | null>(null);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const canSearchResumes = role === 'RECRUITER' || role === 'ROLE_RECRUITER';

  useEffect(() => {
    setRole(getRoleFromToken(accessToken));
  }, [accessToken]);

  const executeSearch = useCallback(
    async (targetTab: SearchTab, targetPage: number) => {
      const parsedCareer =
        careerFilter.trim() !== '' && !Number.isNaN(Number(careerFilter))
          ? Math.max(0, Number(careerFilter))
          : undefined;

      if (targetTab === 'jobs') {
        const data = await fetchJobSearch(
          {
            keyword: keyword || undefined,
            skill: skill || undefined,
            location: location || undefined,
            maxCareer: parsedCareer,
            page: targetPage,
            size
          },
          accessToken
        );
        setJobPage(data);
      } else {
        const data = await fetchResumeSearch(
          {
            keyword: keyword || undefined,
            skill: skill || undefined,
            minCareer: parsedCareer,
            page: targetPage,
            size
          },
          accessToken
        );
        setResumePage(data);
      }
    },
    [keyword, skill, location, careerFilter, size, accessToken]
  );

  useEffect(() => {
    let active = true;
    fetchJobSearch({ page: 0, size: 10 }, accessToken)
      .then((data) => {
        if (active) setJobPage(data);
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
  }, [accessToken]);

  const triggerSearch = async (targetTab: SearchTab, targetPage: number) => {
    setLoading(true);
    setErrorMsg(null);
    try {
      await executeSearch(targetTab, targetPage);
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : '검색 중 오류가 발생했습니다.');
    } finally {
      setLoading(false);
    }
  };

  const handleTabChange = (nextTab: SearchTab) => {
    if (nextTab === 'resumes' && !canSearchResumes) return;
    setTab(nextTab);
    setPage(0);
    void triggerSearch(nextTab, 0);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    void triggerSearch(tab, 0);
  };

  const handlePageChange = (nextPage: number) => {
    setPage(nextPage);
    void triggerSearch(tab, nextPage);
  };

  const currentPageData = tab === 'jobs' ? jobPage : resumePage;

  return (
    <div className='space-y-6 p-6'>
      <div className='flex flex-wrap items-center justify-between gap-3'>
        <h1 className='text-2xl font-bold tracking-tight'>통합 검색</h1>
        <div className='flex gap-2'>
          <Button
            type='button'
            variant={tab === 'jobs' ? 'default' : 'outline'}
            onClick={() => handleTabChange('jobs')}
          >
            채용공고 검색
          </Button>
          {canSearchResumes && (
            <Button
              type='button'
              variant={tab === 'resumes' ? 'default' : 'outline'}
              onClick={() => handleTabChange('resumes')}
            >
              공개 이력서 검색
            </Button>
          )}
        </div>
      </div>

      <form
        onSubmit={handleSubmit}
        className='grid grid-cols-1 gap-3 rounded-lg border p-4 md:grid-cols-5'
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
        {tab === 'jobs' ? (
          <Input
            placeholder='근무지 (예: 서울)'
            value={location}
            onChange={(e) => setLocation(e.target.value)}
          />
        ) : (
          <div className='hidden md:block' />
        )}
        <Input
          type='number'
          min={0}
          placeholder={tab === 'jobs' ? '최대 경력 (년)' : '최소 경력 (년)'}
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

      {tab === 'jobs' && jobPage && (
        <div className='space-y-3'>
          {jobPage.content.length === 0 ? (
            <Card>
              <CardContent className='py-10 text-center text-muted-foreground'>
                조건에 맞는 채용공고가 없습니다.
              </CardContent>
            </Card>
          ) : (
            jobPage.content.map((job) => (
              <Link key={job.id} href={`/dashboard/jobs/${job.id}`} className='block'>
                <Card className='transition-colors hover:bg-muted/50'>
                  <CardHeader className='pb-2'>
                    <div className='flex items-center justify-between gap-2'>
                      <CardTitle className='text-lg'>{job.title}</CardTitle>
                      <span className='text-sm text-muted-foreground'>{job.companyName}</span>
                    </div>
                  </CardHeader>
                  <CardContent className='space-y-2 text-sm'>
                    <div className='flex flex-wrap gap-2 text-muted-foreground'>
                      <span>지역: {job.location || '-'}</span>
                      <span>·</span>
                      <span>
                        경력:{' '}
                        {job.careerYears === 0
                          ? '신입'
                          : job.careerYears !== null && job.careerYears !== undefined
                            ? `${job.careerYears}년 이하`
                            : '무관/미기재'}
                      </span>
                      {job.deadline && (
                        <>
                          <span>·</span>
                          <span>마감일: {job.deadline}</span>
                        </>
                      )}
                    </div>
                    <div className='flex flex-wrap gap-1.5'>
                      {job.requiredSkills?.map((s) => (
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

      {canSearchResumes && tab === 'resumes' && resumePage && (
        <div className='space-y-3'>
          {resumePage.content.length === 0 ? (
            <Card>
              <CardContent className='py-10 text-center text-muted-foreground'>
                조건에 맞는 공개 이력서가 없습니다.
              </CardContent>
            </Card>
          ) : (
            resumePage.content.map((resume) => (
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
                      <span>지역: {resume.location || '-'}</span>
                      <span>·</span>
                      <span>
                        경력:{' '}
                        {resume.careerYears === 0
                          ? '신입'
                          : resume.careerYears !== null && resume.careerYears !== undefined
                            ? `${resume.careerYears}년 이상`
                            : '신입/미기재'}
                      </span>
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

      {currentPageData && currentPageData.totalPages > 0 && (
        <div className='flex items-center justify-between pt-2'>
          <span className='text-sm text-muted-foreground'>
            총 {currentPageData.totalElements}건 · {page + 1} / {currentPageData.totalPages} 페이지
          </span>
          <div className='flex gap-2'>
            <Button
              type='button'
              variant='outline'
              disabled={currentPageData.first || loading}
              onClick={() => handlePageChange(Math.max(0, page - 1))}
            >
              이전
            </Button>
            <Button
              type='button'
              variant='outline'
              disabled={currentPageData.last || loading}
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
