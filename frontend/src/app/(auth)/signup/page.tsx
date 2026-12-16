'use client';
import { Input } from '@/components/ui/input';
import { Button } from '@/components/ui/button';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { api } from '@/lib/api';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue
} from '@/components/ui/select';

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
      alert('가입 완료');
      router.push('/login');
    } catch (error: any) {
      alert(error.message);
    }
  };

  return (
    <form onSubmit={handleSubmit} className='mx-auto mt-20 flex w-80 flex-col gap-3'>
      <Input placeholder='Email' value={email} onChange={(e) => setEmail(e.target.value)} />
      <Input placeholder='Name' value={name} onChange={(e) => setName(e.target.value)} />
      <Input
        placeholder='Password'
        type='password'
        value={password}
        onChange={(e) => setPassword(e.target.value)}
      />
      <Select value={role} onValueChange={(value) => value && setRole(value)}>
        <SelectTrigger>
          <SelectValue placeholder='Select a role' />
        </SelectTrigger>
        <SelectContent>
          <SelectItem value='SEEKER'>SEEKER</SelectItem>
          <SelectItem value='RECRUITER'>RECRUITER</SelectItem>
        </SelectContent>
      </Select>
      <Button type='submit'>SignUp</Button>
    </form>
  );
}
