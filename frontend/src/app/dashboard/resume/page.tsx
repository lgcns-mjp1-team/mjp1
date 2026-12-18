'use client';

import Link from 'next/link';
import { useEffect, useState } from 'react';
import { ResumeView } from '@/components/resume/ResumeView';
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
      <ResumeView resume={resume} />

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
