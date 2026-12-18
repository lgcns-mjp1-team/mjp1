'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { Button, buttonVariants } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow
} from '@/components/ui/table';
import { cn } from '@/lib/utils';
import { api } from '@/lib/api';

// 백엔드 JobPostingDTO.Response 와 같은 모양
type JobPosting = {
  id: number;
  companyName: string;
  title: string;
  jobCategory: string;
  location: string;
  deadline: string;
  status: 'OPEN' | 'CLOSED';
  open: boolean; // 지금 지원 가능한지 (모집 중 + 마감일 안 지남)
  applicantCount: number;
};

// 백엔드 PageResponse 와 같은 모양
type PageResponse<T> = {
  content: T[];
  page: number;
  totalPages: number;
  totalElements: number;
  first: boolean;
  last: boolean;
};

const PAGE_SIZE = 10;
// 탭: 전체 / 모집 중 / 마감 (백엔드 status 값과 같은 이름)
type Filter = 'ALL' | 'OPEN' | 'CLOSED';
const EMPTY_MESSAGE: Record<Filter, string> = {
  ALL: '아직 등록한 공고가 없어요.',
  OPEN: '모집 중인 공고가 없어요.',
  CLOSED: '마감된 공고가 없어요.'
};

export default function MyJobPostingsPage() {
  const [filter, setFilter] = useState<Filter>('ALL'); // 지금 선택한 탭
  const [page, setPage] = useState(0); // 지금 보고 있는 페이지 (0부터)
  const [data, setData] = useState<PageResponse<JobPosting> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // 목록 불러오기
  async function loadPostings(pageNumber: number) {
    setLoading(true);
    setError('');
    try {
      const result = await api(
        `/api/job-postings/me?status=${filter}&page=${pageNumber}&size=${PAGE_SIZE}`
      );
      setData(result);
    } catch (err) {
      setError(err instanceof Error ? err.message : '목록을 불러오지 못했어요');
    } finally {
      setLoading(false);
    }
  }

  // 처음 열릴 때 + 페이지가 바뀔 때마다 다시 불러온다
  useEffect(() => {
    loadPostings(page);
  }, [filter, page]);

  // 탭을 바꾸면 1페이지부터 다시 본다
  function handleFilterChange(value: Filter) {
    setFilter(value);
    setPage(0);
  }

  // [마감] 버튼
  async function handleClose(posting: JobPosting) {
    if (!confirm(`「${posting.title}」 공고를 마감할까요?\n마감하면 다시 수정할 수 없습니다.`))
      return;
    try {
      await api(`/api/job-postings/${posting.id}/close`, { method: 'PATCH' });
      loadPostings(page); // 목록 새로고침
    } catch (err) {
      alert(err instanceof Error ? err.message : '마감에 실패했어요');
    }
  }

  // 상태 배지: 마감 / 기간 만료 / 모집 중 (템플릿 Badge 의 variant 사용)
  function statusBadge(posting: JobPosting) {
    if (posting.status === 'CLOSED') return <Badge variant='secondary'>마감</Badge>;
    if (!posting.open) return <Badge variant='outline'>기간 만료</Badge>;
    return <Badge>모집 중</Badge>;
  }

  return (
    <main className='mx-auto w-full max-w-4xl px-4 py-10'>
      <div className='mb-6 flex items-center justify-between'>
        <div>
          <h1 className='text-2xl font-semibold'>내 채용공고</h1>
          {data && <p className='text-sm text-muted-foreground'>전체 {data.totalElements}개</p>}
        </div>
        {/* 템플릿 방식: 링크에 버튼 모양 입히기 */}
        <Link href='/dashboard/recruiter/jobs/new' className={cn(buttonVariants())}>
          + 새 공고 등록
        </Link>
      </div>

      {/* 탭: 전체 / 모집 중 / 마감 */}
      <Tabs
        value={filter}
        onValueChange={(value) => handleFilterChange(value as Filter)}
        className='mb-4'
      >
        <TabsList>
          <TabsTrigger value='ALL'>전체</TabsTrigger>
          <TabsTrigger value='OPEN'>모집 중</TabsTrigger>
          <TabsTrigger value='CLOSED'>마감</TabsTrigger>
        </TabsList>
      </Tabs>

      {/* 불러오는 중 / 오류 / 비어 있음 */}
      {loading && <p className='py-10 text-center text-sm text-muted-foreground'>불러오는 중...</p>}
      {error && (
        <p className='rounded-lg bg-destructive/10 px-3 py-2 text-sm text-destructive'>{error}</p>
      )}
      {!loading && !error && data?.content.length === 0 && (
        <p className='py-10 text-center text-sm text-muted-foreground'>{EMPTY_MESSAGE[filter]}</p>
      )}

      {/* 목록 표 (템플릿 Table) */}
      {!loading && !error && data && data.content.length > 0 && (
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>제목</TableHead>
              <TableHead>직무</TableHead>
              <TableHead>지역</TableHead>
              <TableHead>마감일</TableHead>
              <TableHead>지원자</TableHead>
              <TableHead>상태</TableHead>
              <TableHead />
            </TableRow>
          </TableHeader>
          <TableBody>
            {data.content.map((posting) => (
              <TableRow key={posting.id}>
                <TableCell>
                  <Link
                    href={`/dashboard/jobs/${posting.id}`}
                    className='font-medium hover:underline'
                  >
                    {posting.title}
                  </Link>
                  <div className='text-xs text-muted-foreground'>{posting.companyName}</div>
                </TableCell>
                <TableCell>{posting.jobCategory}</TableCell>
                <TableCell>{posting.location}</TableCell>
                <TableCell>{posting.deadline}</TableCell>
                <TableCell>
                  {/* 누르면 이 공고의 지원자 화면으로 */}
                  <Link
                    href={`/dashboard/recruiter/jobs/${posting.id}/applicants`}
                    className='hover:underline'
                  >
                    {posting.applicantCount}명
                  </Link>
                </TableCell>
                <TableCell>{statusBadge(posting)}</TableCell>
                <TableCell className='text-right'>
                  {/* 마감된 공고는 수정·마감 버튼을 보여 주지 않는다 (백엔드도 409 로 막음) */}
                  {posting.status === 'OPEN' && (
                    <div className='flex justify-end gap-2'>
                      <Link
                        href={`/dashboard/recruiter/jobs/${posting.id}/edit`}
                        className={cn(buttonVariants({ variant: 'outline', size: 'sm' }))}
                      >
                        수정
                      </Link>
                      <Button variant='outline' size='sm' onClick={() => handleClose(posting)}>
                        마감
                      </Button>
                    </div>
                  )}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      )}

      {/* 페이지 이동 */}
      {data && data.totalPages > 1 && (
        <div className='mt-6 flex items-center justify-center gap-3 text-sm'>
          <Button
            variant='outline'
            size='sm'
            disabled={data.first}
            onClick={() => setPage(page - 1)}
          >
            이전
          </Button>
          <span>
            {data.page + 1} / {data.totalPages}
          </span>
          <Button
            variant='outline'
            size='sm'
            disabled={data.last}
            onClick={() => setPage(page + 1)}
          >
            다음
          </Button>
        </div>
      )}
    </main>
  );
}
