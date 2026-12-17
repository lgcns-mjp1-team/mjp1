'use client';

import { useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';
import ResumeForm from '@/components/resume/ResumeForm';
import {
  createMyResume,
  getMyResume,
  toRequest,
  updateMyResume,
  type Resume,
  type ResumeRequest
} from '@/lib/resume-api';

// 이력서 작성·수정 (이미 있으면 수정, 없으면 작성)
export default function ResumeEditPage() {
  const router = useRouter();
  const [existing, setExisting] = useState<Resume | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getMyResume()
      .then(setExisting)
      .finally(() => setLoading(false));
  }, []);

  async function handleSubmit(req: ResumeRequest) {
    if (existing) await updateMyResume(req);
    else await createMyResume(req);
    router.push('/dashboard/resume');
  }

  return (
    <main className='mx-auto w-full max-w-3xl px-6 py-10'>
      <h1 className='mb-6 text-2xl font-bold'>{existing ? '이력서 수정' : '이력서 작성'}</h1>
      {loading ? (
        <p className='text-muted-foreground'>불러오는 중...</p>
      ) : (
        <ResumeForm
          initial={existing ? toRequest(existing) : undefined}
          submitLabel={existing ? '수정 완료' : '등록하기'}
          onSubmit={handleSubmit}
        />
      )}
    </main>
  );
}
