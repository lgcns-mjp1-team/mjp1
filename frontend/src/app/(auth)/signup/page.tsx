'use client';
import { Input } from '@/components/ui/input';
import { Button } from '@/components/ui/button';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { api } from '@/lib/api';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue
} from '@/components/ui/select';

// 서버로 보내는 값(SEEKER / RECRUITER)과 화면에 보여 주는 한글 이름
const roleLabels: Record<string, string> = {
  SEEKER: '구직자',
  RECRUITER: '채용담당자'
};

export default function SignupPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [name, setName] = useState('');
  const [role, setRole] = useState('SEEKER');

  const router = useRouter();

  const handleSubmit = async (e: { preventDefault: () => void }) => {
    e.preventDefault();

    try {
      await api('/api/auth/signup', {
        method: 'POST',
        body: JSON.stringify({ email, password, name, role })
      });
      alert('가입이 완료됐어요');
      router.push('/login');
    } catch (error: any) {
      alert(error.message);
    }
  };

  return (
    <form onSubmit={handleSubmit} className='mx-auto mt-20 flex w-80 flex-col gap-3'>
      <Input placeholder='이메일' value={email} onChange={(e) => setEmail(e.target.value)} />
      <Input placeholder='이름' value={name} onChange={(e) => setName(e.target.value)} />
      <Input
        placeholder='비밀번호'
        type='password'
        value={password}
        onChange={(e) => setPassword(e.target.value)}
      />
      <Select value={role} onValueChange={(value) => value && setRole(value)}>
        <SelectTrigger>
          <SelectValue placeholder='역할 선택'>{roleLabels[role]}</SelectValue>
        </SelectTrigger>
        <SelectContent>
          <SelectItem value='SEEKER'>구직자</SelectItem>
          <SelectItem value='RECRUITER'>채용담당자</SelectItem>
        </SelectContent>
      </Select>
      <Button type='submit'>회원가입</Button>
      <p className='text-muted-foreground text-center text-sm'>
        이미 계정이 있나요?{' '}
        <Link href='/login' className='text-primary underline'>
          로그인
        </Link>
      </p>
    </form>
  );
}
