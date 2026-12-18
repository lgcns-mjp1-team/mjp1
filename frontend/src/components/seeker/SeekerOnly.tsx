'use client';

import { useRouter } from 'next/navigation';
import { useEffect } from 'react';
import { useMeStore } from '@/stores/me';

// 구직자 전용 화면 보호: 채용담당자가 주소로 직접 들어오면 채용담당자 홈(내 공고)으로 보낸다
// (로그인 정보 me 는 상위 AuthGuard 가 먼저 불러온다)
export function SeekerOnly({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const isRecruiter = useMeStore((s) => s.me?.role === 'RECRUITER');

  useEffect(() => {
    if (isRecruiter) router.replace('/dashboard/recruiter/jobs');
  }, [isRecruiter, router]);

  // 이동하는 동안에는 아무것도 그리지 않는다 (구직자 API 도 호출하지 않음)
  if (isRecruiter) return null;
  return <>{children}</>;
}
