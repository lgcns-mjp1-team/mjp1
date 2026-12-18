'use client';

import { Input } from '@/components/ui/input';
import { Button } from '@/components/ui/button';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  const router = useRouter();

  const handleSubmit = async (e: { preventDefault: () => void }) => {
    e.preventDefault();

    const res = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/api/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ email, password })
    });

    const json = await res.json();

    if (!json.success) {
      alert(json.error?.message ?? '로그인에 실패했어요');
      return;
    }

    localStorage.setItem('accessToken', json.data.accessToken);

    // 역할별 첫 화면: 채용담당자는 내 공고, 구직자는 홈
    router.push(json.data.role === 'RECRUITER' ? '/dashboard/recruiter/jobs' : '/dashboard');
  };

  return (
    <form onSubmit={handleSubmit} className='mx-auto mt-20 flex w-80 flex-col gap-3'>
      <Input placeholder='이메일' value={email} onChange={(e) => setEmail(e.target.value)} />
      <Input
        placeholder='비밀번호'
        type='password'
        value={password}
        onChange={(e) => setPassword(e.target.value)}
      />
      <Button type='submit'>로그인</Button>
      <p className='text-muted-foreground text-center text-sm'>
        계정이 없나요?{' '}
        <Link href='/signup' className='text-primary underline'>
          회원가입
        </Link>
      </p>
    </form>
  );
}
