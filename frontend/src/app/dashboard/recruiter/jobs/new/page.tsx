'use client';

import { useState, type ChangeEvent, type FormEvent } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { Button, buttonVariants } from '@/components/ui/button';
import { cn } from '@/lib/utils';
import { api } from '@/lib/api';

// 입력칸 공통 모양
const inputClass = 'w-full rounded-lg border px-3 py-2 text-sm';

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
      await api('/api/job-postings', {
        method: 'POST',
        body: JSON.stringify({ ...values, minCareerYears: Number(values.minCareerYears) })
      });
      router.push('/dashboard/recruiter/jobs'); // 등록되면 내 공고 목록으로 이동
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
      <p className='mb-8 text-sm text-gray-500'>모집할 포지션의 정보를 입력해 주세요.</p>

      <form onSubmit={handleSubmit} className='flex flex-col gap-5'>
        <div className='flex flex-col gap-1.5'>
          <label htmlFor='companyName' className='text-sm font-medium'>
            회사명
          </label>
          <input
            id='companyName'
            name='companyName'
            value={values.companyName}
            onChange={handleChange}
            placeholder='예) 가나다소프트'
            className={inputClass}
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <label htmlFor='title' className='text-sm font-medium'>
            공고 제목
          </label>
          <input
            id='title'
            name='title'
            value={values.title}
            onChange={handleChange}
            placeholder='예) Spring Boot 백엔드 개발자'
            className={inputClass}
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <label htmlFor='jobCategory' className='text-sm font-medium'>
            직무
          </label>
          <select
            id='jobCategory'
            name='jobCategory'
            value={values.jobCategory}
            onChange={handleChange}
            className={inputClass}
          >
            <option value=''>선택하세요</option>
            <option value='백엔드'>백엔드</option>
            <option value='프론트엔드'>프론트엔드</option>
            <option value='풀스택'>풀스택</option>
            <option value='데이터'>데이터</option>
            <option value='AI'>AI</option>
            <option value='기타'>기타</option>
          </select>
        </div>

        <div className='flex flex-col gap-1.5'>
          <label htmlFor='requiredSkills' className='text-sm font-medium'>
            요구 기술 (쉼표로 구분)
          </label>
          <input
            id='requiredSkills'
            name='requiredSkills'
            value={values.requiredSkills}
            onChange={handleChange}
            placeholder='예) Java, Spring Boot, JPA'
            className={inputClass}
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <label htmlFor='minCareerYears' className='text-sm font-medium'>
            최소 경력 (년, 신입은 0)
          </label>
          <input
            id='minCareerYears'
            name='minCareerYears'
            type='number'
            min={0}
            max={30}
            value={values.minCareerYears}
            onChange={handleChange}
            className={inputClass}
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <label htmlFor='location' className='text-sm font-medium'>
            근무 지역
          </label>
          <select
            id='location'
            name='location'
            value={values.location}
            onChange={handleChange}
            className={inputClass}
          >
            <option value=''>선택하세요</option>
            <option value='서울'>서울</option>
            <option value='경기'>경기</option>
            <option value='인천'>인천</option>
            <option value='부산'>부산</option>
            <option value='기타 지역'>기타 지역</option>
            <option value='원격'>원격</option>
          </select>
        </div>

        <div className='flex flex-col gap-1.5'>
          <label htmlFor='deadline' className='text-sm font-medium'>
            마감일
          </label>
          <input
            id='deadline'
            name='deadline'
            type='date'
            value={values.deadline}
            onChange={handleChange}
            className={inputClass}
          />
        </div>

        <div className='flex flex-col gap-1.5'>
          <label htmlFor='description' className='text-sm font-medium'>
            상세 설명
          </label>
          <textarea
            id='description'
            name='description'
            rows={8}
            value={values.description}
            onChange={handleChange}
            placeholder='담당 업무, 자격 요건, 우대 사항 등을 적어 주세요'
            className={inputClass}
          />
        </div>

        {/* 결과 메시지 */}
        {error && <p className='rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600'>{error}</p>}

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
