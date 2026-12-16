'use client';

import { Input } from '@/components/ui/input';
import { Button } from '@/components/ui/button';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { api } from '@/lib/api';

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

    router.push('/dashboard');
  };

  return (
    <form onSubmit={handleSubmit} className='mx-auto mt-20 flex w-80 flex-col gap-3'>
      <Input placeholder='Email' value={email} onChange={(e) => setEmail(e.target.value)} />
      <Input
        placeholder='Password'
        type='password'
        value={password}
        onChange={(e) => setPassword(e.target.value)}
      />
      <Button type='submit'>Login</Button>
    </form>
  );
}
