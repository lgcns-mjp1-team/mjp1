'use client';

import { useState, type ChangeEvent, type FormEvent } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { Button, buttonVariants } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { NativeSelect, NativeSelectOption } from '@/components/ui/native-select';
import { Textarea } from '@/components/ui/textarea';
import { cn } from '@/lib/utils';
import { api } from '@/lib/api';

const emptyForm = {
  companyName: '',
  title: '',
  jobCategory: '',
  requiredSkills: '',
  minCareerYears: '',
  location: '',
  description: '',
  deadline: ''
};

export default function NewJobPostingPage() {
  const router = useRouter(); // 화면 이동용
  const [values, setValues] = useState(emptyForm); // 입력값 8개
  const [submitting, setSubmitting] = useState(false); // 등록 중인지
  const [error, setError] = useState(''); // 실패 메시지

  // 칸이 바뀌면 그 칸 값만 바꾼다
  function handleChange(
    e: ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>
  ) {
    const { name, value } = e.target;
    setValues({ ...values, [name]: value });
  }

  // 공고 등록 버튼
  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const created = await api('/api/job-postings', {
        method: 'POST',
        body: JSON.stringify({ ...values, minCareerYears: Number(values.minCareerYears) })
      });
      router.replace(`/dashboard/jobs/${created.id}`); // 등록 화면을 상세 화면으로 바꿔치기 (뒤로 가면 목록)
    } catch (err) {
      setError(err instanceof Error ? err.message : '등록에 실패했습니다.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className='mx-auto w-full max-w-2xl px-4 py-10'>
      {/* 내 공고 목록으로 */}
      <Link
        href='/dashboard/recruiter/jobs'
        className={cn(buttonVariants({ variant: 'ghost', size: 'sm' }), 'mb-4 -ml-2')}
      >
        ← 내 공고 목록
      </Link>
      <h1 className='text-2xl font-semibold'>채용공고 등록</h1>
      <p className='mb-8 text-sm text-muted-foreground'>모집할 포지션의 정보를 입력해 주세요.</p>

      <form onSubmit={handleSubmit} className='flex flex-col gap-5'>
        <div className='flex flex-col gap-1.5'>
          <Label htmlFor='companyName'>회사명</Label>
          <Input
            id='companyName'
            name='companyName'
            value={values.companyName}
            onChange={handleChange}
            placeholder='예) 가나다소프트'
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <Label htmlFor='title'>공고 제목</Label>
          <Input
            id='title'
            name='title'
            value={values.title}
            onChange={handleChange}
            placeholder='예) Spring Boot 백엔드 개발자'
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <Label htmlFor='jobCategory'>직무</Label>
          <NativeSelect
            id='jobCategory'
            name='jobCategory'
            value={values.jobCategory}
            onChange={handleChange}
            className='w-full'
          >
            <NativeSelectOption value=''>선택하세요</NativeSelectOption>
            <NativeSelectOption value='백엔드'>백엔드</NativeSelectOption>
            <NativeSelectOption value='프론트엔드'>프론트엔드</NativeSelectOption>
            <NativeSelectOption value='풀스택'>풀스택</NativeSelectOption>
            <NativeSelectOption value='데이터'>데이터</NativeSelectOption>
            <NativeSelectOption value='AI'>AI</NativeSelectOption>
            <NativeSelectOption value='기타'>기타</NativeSelectOption>
          </NativeSelect>
        </div>

        <div className='flex flex-col gap-1.5'>
          <Label htmlFor='requiredSkills'>요구 기술 (쉼표로 구분)</Label>
          <Input
            id='requiredSkills'
            name='requiredSkills'
            value={values.requiredSkills}
            onChange={handleChange}
            placeholder='예) Java, Spring Boot, JPA'
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <Label htmlFor='minCareerYears'>최소 경력 (년, 신입은 0)</Label>
          <Input
            id='minCareerYears'
            name='minCareerYears'
            type='number'
            min={0}
            max={30}
            value={values.minCareerYears}
            onChange={handleChange}
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <Label htmlFor='location'>근무 지역</Label>
          <NativeSelect
            id='location'
            name='location'
            value={values.location}
            onChange={handleChange}
            className='w-full'
          >
            <NativeSelectOption value=''>선택하세요</NativeSelectOption>
            <NativeSelectOption value='서울'>서울</NativeSelectOption>
            <NativeSelectOption value='경기'>경기</NativeSelectOption>
            <NativeSelectOption value='인천'>인천</NativeSelectOption>
            <NativeSelectOption value='부산'>부산</NativeSelectOption>
            <NativeSelectOption value='기타 지역'>기타 지역</NativeSelectOption>
            <NativeSelectOption value='원격'>원격</NativeSelectOption>
          </NativeSelect>
        </div>

        <div className='flex flex-col gap-1.5'>
          <Label htmlFor='deadline'>마감일</Label>
          <Input
            id='deadline'
            name='deadline'
            type='date'
            value={values.deadline}
            onChange={handleChange}
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <Label htmlFor='description'>상세 설명</Label>
          <Textarea
            id='description'
            name='description'
            rows={8}
            value={values.description}
            onChange={handleChange}
            placeholder='담당 업무, 자격 요건, 우대 사항 등을 적어 주세요'
          />
        </div>

        {/* 결과 메시지 */}
        {error && (
          <p className='rounded-lg bg-destructive/10 px-3 py-2 text-sm text-destructive'>{error}</p>
        )}

        {/* 취소(뒤로 가기) / 공고 등록 */}
        <div className='flex justify-end gap-2'>
          <Button type='button' variant='outline' size='lg' onClick={() => router.back()}>
            취소
          </Button>
          <Button type='submit' size='lg' disabled={submitting} className='px-6'>
            {submitting ? '등록 중...' : '공고 등록'}
          </Button>
        </div>
      </form>
    </main>
  );
}
