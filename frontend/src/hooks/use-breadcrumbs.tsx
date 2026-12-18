'use client';

import { usePathname } from 'next/navigation';
import { useMemo } from 'react';
import { useBreadcrumbStore } from '@/stores/breadcrumb';

type BreadcrumbItem = {
  title: string;
  link: string;
};

// 주소 조각 → 화면에 보여 줄 한글 제목
const segmentTitles: Record<string, string> = {
  dashboard: '홈',
  overview: '홈',
  mypage: '마이페이지',
  chat: '챗봇',
  jobs: '공고',
  recruiter: '채용담당자',
  applicants: '지원자',
  applications: '지원',
  candidates: '인재 추천',
  resumes: '이력서',
  edit: '수정',
  new: '등록'
};

// 페이지가 없는 중간 주소는 실제 있는 화면으로 연결 (눌렀을 때 404 방지)
const linkOverrides: Record<string, string> = {
  '/dashboard/recruiter': '/dashboard/recruiter/jobs'
};

export function useBreadcrumbs() {
  const pathname = usePathname();
  const detailTitle = useBreadcrumbStore((s) => s.title);
  return useMemo(() => {
    // 홈 화면은 "홈" 하나만 보여 준다
    if (pathname === '/dashboard' || pathname === '/dashboard/overview') {
      return [{ title: '홈', link: '/dashboard' }];
    }

    const segments = pathname.split('/').filter(Boolean);
    const items: BreadcrumbItem[] = [];

    segments.forEach((segment, index) => {
      const path = `/${segments.slice(0, index + 1).join('/')}`;
      // 숫자(공고 id 등)는 번호 대신 "상세"로 표시
      const title = /^\d+$/.test(segment)
        ? (detailTitle ?? '상세')
        : (segmentTitles[segment] ?? segment);
      items.push({ title, link: linkOverrides[path] ?? path });
    });

    return items;
  }, [pathname, detailTitle]);
}
