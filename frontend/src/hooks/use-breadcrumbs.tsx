'use client';

import { usePathname } from 'next/navigation';
import { useMemo } from 'react';
import { useBreadcrumbStore } from '@/stores/breadcrumb';
import { useMeStore } from '@/stores/me';

type BreadcrumbItem = {
  title: string;
  link: string;
};

// 주소 조각 → 화면에 보여 줄 한글 제목
const segmentTitles: Record<string, string> = {
  dashboard: '홈',
  overview: '홈',
  mypage: '마이페이지',
  chat: 'AI 채용 도우미',
  jobs: '공고',
  recruiter: '채용담당자',
  applicants: '지원자',
  applications: '지원',
  resume: '이력서',
  resumes: '이력서',
  edit: '수정',
  new: '등록'
};

// 페이지가 없는 중간 주소는 실제 있는 화면으로 연결 (눌렀을 때 404 방지)
const linkOverrides: Record<string, string> = {
  '/dashboard/recruiter': '/dashboard/recruiter/jobs'
};

const RECRUITER_HOME = '/dashboard/recruiter/jobs';

export function useBreadcrumbs() {
  const pathname = usePathname();
  const detailTitle = useBreadcrumbStore((s) => s.title);
  const role = useMeStore((s) => s.me?.role);

  return useMemo(() => {
    const isRecruiter = role === 'RECRUITER';
    // 역할별 홈: 채용담당자는 내 공고, 구직자는 공고 검색
    const homeLink = isRecruiter ? RECRUITER_HOME : '/dashboard';
    // 채용담당자 전용 화면(/dashboard/recruiter/...)인지
    const inRecruiterArea =
      isRecruiter &&
      (pathname.startsWith('/dashboard/recruiter') || pathname.startsWith('/dashboard/resumes'));

    // 챗봇 화면은 "홈 /" 없이 제목만 보여 준다
    if (pathname.startsWith('/dashboard/chat')) {
      return [{ title: 'AI 채용 도우미', link: '/dashboard/chat' }];
    }
    // 홈 화면은 "홈" 하나만 보여 준다
    if (pathname === '/dashboard' || pathname === '/dashboard/overview') {
      return [{ title: '홈', link: homeLink }];
    }
    // 채용담당자의 홈(내 공고)은 "내 공고" 하나만
    if (isRecruiter && pathname === RECRUITER_HOME) {
      return [{ title: '내 공고', link: RECRUITER_HOME }];
    }

    // 공고 상세는 "홈 / 공고 /"를 빼고 기업명 하나만 보여 준다
    if (/^\/dashboard\/jobs\/\d+/.test(pathname)) {
      return [{ title: detailTitle ?? '공고', link: pathname }];
    }

    const segments = pathname.split('/').filter(Boolean);
    const items: BreadcrumbItem[] = [];

    segments.forEach((segment, index) => {
      // 채용담당자 화면은 "홈 / 채용담당자"를 빼고 "내 공고"부터 시작
      if (inRecruiterArea && (segment === 'dashboard' || segment === 'recruiter')) return;

      // 지원 이력서 상세는 "지원 / 상세" 대신 "이력서 상세" 하나만
      if (segment === 'applications' && /^\d+$/.test(segments[index + 1] ?? '')) return;

      const path = `/${segments.slice(0, index + 1).join('/')}`;
      let title: string;
      if (/^\d+$/.test(segment)) {
        // 숫자(공고 id 등)는 번호 대신 상세 제목, 없으면 "상세"
        title = segments[index - 1] === 'applications' ? '이력서 상세' : (detailTitle ?? '상세');
      } else if (inRecruiterArea && segment === 'jobs') {
        title = '내 공고';
      } else if (inRecruiterArea && segment === 'resumes') {
        title = '이력서 검색';
      } else {
        title = segmentTitles[segment] ?? segment;
      }
      const link = segment === 'dashboard' ? homeLink : (linkOverrides[path] ?? path);
      items.push({ title, link });
    });

    return items;
  }, [pathname, detailTitle, role]);
}
