'use client';

import { useState } from 'react';
import { Button } from '@/components/ui/button';
import { Checkbox } from '@/components/ui/checkbox';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { NativeSelect, NativeSelectOption } from '@/components/ui/native-select';
import { RadioGroup, RadioGroupItem } from '@/components/ui/radio-group';
import { Textarea } from '@/components/ui/textarea';
import type { Activity, Career, Certificate, Education, ResumeRequest } from '@/lib/resume-api';
import { RegionSelect } from '@/components/form/RegionSelect';
import { SkillInput } from '@/components/form/SkillInput';

// 사람인 이력서 항목 기준 작성 폼
// 기본·희망조건 → 학력 → 경력 → 자격증·어학 → 인턴·대외활동·교육 → 스킬·포트폴리오 → 자기소개서

type Props = {
  initial?: ResumeRequest;
  submitLabel: string;
  onSubmit: (req: ResumeRequest) => Promise<void>;
};

const SCHOOL_TYPES = ['고등학교', '대학(2,3년)', '대학교(4년)', '대학원'];
const GRADUATION = ['졸업', '졸업예정', '재학중', '휴학', '중퇴'];
const EMPLOYMENT = ['정규직', '계약직', '인턴', '프리랜서'];
const ACTIVITY_TYPES = ['교육이수', '인턴', '대외활동', '프로젝트', '수상'];

const NEW_EDUCATION: Education = {
  schoolType: '대학교(4년)',
  schoolName: '',
  major: '',
  startDate: '',
  endDate: '',
  graduationStatus: '졸업',
  gpa: ''
};
const NEW_CAREER: Career = {
  companyName: '',
  department: '',
  position: '',
  startDate: '',
  endDate: '',
  currentlyEmployed: false,
  duties: ''
};
const NEW_CERTIFICATE: Certificate = { name: '', issuer: '', score: '', acquiredDate: '' };
const NEW_ACTIVITY: Activity = {
  activityType: '교육이수',
  name: '',
  startDate: '',
  endDate: '',
  description: ''
};

const EMPTY: ResumeRequest = {
  title: '',
  careerType: 'NEW',
  desiredJob: '',
  desiredLocation: '',
  employmentType: '정규직',
  desiredSalary: '회사 내규에 따름',
  skills: '',
  portfolioUrl: '',
  educations: [{ ...NEW_EDUCATION }],
  careers: [],
  certificates: [],
  activities: [],
  coverLetter: '',
  isPublic: false
};

// 백엔드 @Valid 규칙과 같은 기준으로 화면에서도 먼저 검사한다
// 목록 항목 오류는 "educations.0.schoolName" 같은 키로 저장한다
function validate(v: ResumeRequest): Record<string, string> {
  const e: Record<string, string> = {};
  if (!v.title.trim()) e.title = '이력서 제목을 입력해 주세요';
  else if (v.title.length > 100) e.title = '제목은 100자 이내로 입력해 주세요';
  if (!v.desiredJob.trim()) e.desiredJob = '희망 직무를 입력해 주세요';
  else if (v.desiredJob.length > 50) e.desiredJob = '희망 직무는 50자 이내로 입력해 주세요';
  if (!v.skills.trim()) e.skills = '기술 스택을 입력해 주세요';
  else if (v.skills.length > 500) e.skills = '기술 스택은 500자 이내로 입력해 주세요';
  if (v.portfolioUrl.length > 300) e.portfolioUrl = '300자 이내로 입력해 주세요';

  v.educations.forEach((ed, i) => {
    if (!ed.schoolName.trim()) e[`educations.${i}.schoolName`] = '학교명을 입력해 주세요';
  });
  v.careers.forEach((c, i) => {
    if (!c.companyName.trim()) e[`careers.${i}.companyName`] = '회사명을 입력해 주세요';
    if (!c.startDate) e[`careers.${i}.startDate`] = '입사 년월을 입력해 주세요';
  });
  if (v.careerType === 'EXPERIENCED' && v.careers.length === 0)
    e.careers = '경력으로 선택했다면 경력을 1개 이상 추가해 주세요';
  v.certificates.forEach((c, i) => {
    if (!c.name.trim()) e[`certificates.${i}.name`] = '이름을 입력해 주세요';
  });
  v.activities.forEach((a, i) => {
    if (!a.name.trim()) e[`activities.${i}.name`] = '활동명을 입력해 주세요';
  });

  if (!v.coverLetter.trim()) e.coverLetter = '자기소개서를 입력해 주세요';
  else if (v.coverLetter.length > 5000) e.coverLetter = '자기소개서는 5000자 이내로 입력해 주세요';
  return e;
}

export default function ResumeForm({ initial, submitLabel, onSubmit }: Props) {
  const [form, setForm] = useState<ResumeRequest>(initial ?? EMPTY);
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);
  const [serverError, setServerError] = useState('');

  function change<K extends keyof ResumeRequest>(key: K, value: ResumeRequest[K]) {
    setForm((prev) => ({ ...prev, [key]: value }));
  }

  // 목록(학력·경력·자격증·활동) 공통: 한 줄 수정 / 추가 / 삭제
  type ListKey = 'educations' | 'careers' | 'certificates' | 'activities';
  function changeItem<K extends ListKey>(
    key: K,
    index: number,
    patch: Partial<ResumeRequest[K][number]>
  ) {
    setForm((prev) => ({
      ...prev,
      [key]: prev[key].map((item, i) => (i === index ? { ...item, ...patch } : item))
    }));
  }
  function addItem<K extends ListKey>(key: K, item: ResumeRequest[K][number]) {
    setForm((prev) => ({ ...prev, [key]: [...prev[key], { ...item }] }));
  }
  function removeItem(key: ListKey, index: number) {
    setForm((prev) => ({ ...prev, [key]: prev[key].filter((_, i) => i !== index) }));
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    const found = validate(form);
    setErrors(found);
    if (Object.keys(found).length > 0) {
      setServerError('입력하지 않은 필수 항목이 있어요. 빨간 글씨를 확인해 주세요.');
      return;
    }
    setSubmitting(true);
    setServerError('');
    try {
      await onSubmit(form);
    } catch (err) {
      setServerError(err instanceof Error ? err.message : '저장하지 못했습니다');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} className='flex flex-col gap-8'>
      {/* 기본 정보 */}
      <Section title='기본 정보' desc='이름·연락처·이메일은 회원 정보에서 가져와요.'>
        <Field label='이력서 제목' error={errors.title} required>
          <Input
            value={form.title}
            onChange={(e) => change('title', e.target.value)}
            placeholder='예) 꾸준히 성장하는 신입 백엔드 개발자입니다'
          />
        </Field>
        <Field label='신입 / 경력' required>
          <RadioGroup
            className='flex gap-4'
            value={form.careerType}
            onValueChange={(value) => change('careerType', value as ResumeRequest['careerType'])}
          >
            {(
              [
                ['NEW', '신입'],
                ['EXPERIENCED', '경력']
              ] as const
            ).map(([value, label]) => (
              <Label key={value} className='font-normal'>
                <RadioGroupItem value={value} />
                {label}
              </Label>
            ))}
          </RadioGroup>
        </Field>
      </Section>

      {/* 희망 근무 조건 */}
      <Section title='희망 근무 조건'>
        <div className='grid gap-4 sm:grid-cols-2'>
          <Field label='희망 직무' error={errors.desiredJob} required>
            <Input
              value={form.desiredJob}
              onChange={(e) => change('desiredJob', e.target.value)}
              placeholder='예) 백엔드 개발자'
            />
          </Field>
          <div className='sm:col-span-2'>
            <Field label='희망 근무지역 (최대 5개)'>
              <RegionSelect
                value={form.desiredLocation}
                onChange={(v) => change('desiredLocation', v)}
                multiple
              />
            </Field>
          </div>
          <Field label='고용 형태'>
            <NativeSelect
              className='w-full'
              value={form.employmentType}
              onChange={(e) => change('employmentType', e.target.value)}
            >
              {EMPLOYMENT.map((v) => (
                <NativeSelectOption key={v}>{v}</NativeSelectOption>
              ))}
            </NativeSelect>
          </Field>
          <Field label='희망 연봉'>
            <Input
              value={form.desiredSalary}
              onChange={(e) => change('desiredSalary', e.target.value)}
              placeholder='예) 회사 내규에 따름 / 3,500만원'
            />
          </Field>
        </div>
      </Section>

      {/* 학력 */}
      <Section
        title='학력'
        onAdd={() => addItem('educations', NEW_EDUCATION)}
        empty={form.educations.length === 0}
      >
        {form.educations.map((ed, i) => (
          <ItemBox key={i} onRemove={() => removeItem('educations', i)}>
            <div className='grid gap-3 sm:grid-cols-3'>
              <Field label='학교 구분'>
                <NativeSelect
                  className='w-full'
                  value={ed.schoolType}
                  onChange={(e) => changeItem('educations', i, { schoolType: e.target.value })}
                >
                  {SCHOOL_TYPES.map((v) => (
                    <NativeSelectOption key={v}>{v}</NativeSelectOption>
                  ))}
                </NativeSelect>
              </Field>
              <Field label='학교명' error={errors[`educations.${i}.schoolName`]} required>
                <Input
                  value={ed.schoolName}
                  onChange={(e) => changeItem('educations', i, { schoolName: e.target.value })}
                />
              </Field>
              <Field label='전공'>
                <Input
                  value={ed.major}
                  onChange={(e) => changeItem('educations', i, { major: e.target.value })}
                />
              </Field>
              <Field label='입학 년월'>
                <Input
                  type='month'
                  value={ed.startDate}
                  onChange={(e) => changeItem('educations', i, { startDate: e.target.value })}
                />
              </Field>
              <Field label='졸업 년월'>
                <Input
                  type='month'
                  value={ed.endDate}
                  onChange={(e) => changeItem('educations', i, { endDate: e.target.value })}
                />
              </Field>
              <Field label='졸업 상태'>
                <NativeSelect
                  className='w-full'
                  value={ed.graduationStatus}
                  onChange={(e) =>
                    changeItem('educations', i, { graduationStatus: e.target.value })
                  }
                >
                  {GRADUATION.map((v) => (
                    <NativeSelectOption key={v}>{v}</NativeSelectOption>
                  ))}
                </NativeSelect>
              </Field>
              <Field label='학점'>
                <Input
                  value={ed.gpa}
                  onChange={(e) => changeItem('educations', i, { gpa: e.target.value })}
                  placeholder='예) 3.8/4.5'
                />
              </Field>
            </div>
          </ItemBox>
        ))}
      </Section>

      {/* 경력 */}
      <Section
        title='경력'
        onAdd={() => addItem('careers', NEW_CAREER)}
        empty={form.careers.length === 0}
        error={errors.careers}
      >
        {form.careers.map((c, i) => (
          <ItemBox key={i} onRemove={() => removeItem('careers', i)}>
            <div className='grid gap-3 sm:grid-cols-3'>
              <Field label='회사명' error={errors[`careers.${i}.companyName`]} required>
                <Input
                  value={c.companyName}
                  onChange={(e) => changeItem('careers', i, { companyName: e.target.value })}
                />
              </Field>
              <Field label='부서'>
                <Input
                  value={c.department}
                  onChange={(e) => changeItem('careers', i, { department: e.target.value })}
                />
              </Field>
              <Field label='직급·직책'>
                <Input
                  value={c.position}
                  onChange={(e) => changeItem('careers', i, { position: e.target.value })}
                  placeholder='예) 사원'
                />
              </Field>
              <Field label='입사 년월' error={errors[`careers.${i}.startDate`]} required>
                <Input
                  type='month'
                  value={c.startDate}
                  onChange={(e) => changeItem('careers', i, { startDate: e.target.value })}
                />
              </Field>
              <Field label='퇴사 년월'>
                <Input
                  type='month'
                  value={c.endDate}
                  disabled={c.currentlyEmployed}
                  onChange={(e) => changeItem('careers', i, { endDate: e.target.value })}
                />
              </Field>
              <Label className='self-end pb-2 font-normal'>
                <Checkbox
                  checked={c.currentlyEmployed}
                  onCheckedChange={(checked) =>
                    changeItem('careers', i, { currentlyEmployed: checked, endDate: '' })
                  }
                />
                재직중
              </Label>
            </div>
            <Field label='담당 업무'>
              <Textarea
                className='min-h-20'
                value={c.duties}
                onChange={(e) => changeItem('careers', i, { duties: e.target.value })}
                placeholder='맡았던 업무와 성과를 적어 주세요'
              />
            </Field>
          </ItemBox>
        ))}
      </Section>

      {/* 자격증·어학 */}
      <Section
        title='자격증 · 어학'
        onAdd={() => addItem('certificates', NEW_CERTIFICATE)}
        empty={form.certificates.length === 0}
      >
        {form.certificates.map((c, i) => (
          <ItemBox key={i} onRemove={() => removeItem('certificates', i)}>
            <div className='grid gap-3 sm:grid-cols-4'>
              <Field label='이름' error={errors[`certificates.${i}.name`]} required>
                <Input
                  value={c.name}
                  onChange={(e) => changeItem('certificates', i, { name: e.target.value })}
                  placeholder='예) 정보처리기사, TOEIC'
                />
              </Field>
              <Field label='발행처'>
                <Input
                  value={c.issuer}
                  onChange={(e) => changeItem('certificates', i, { issuer: e.target.value })}
                />
              </Field>
              <Field label='점수·급수'>
                <Input
                  value={c.score}
                  onChange={(e) => changeItem('certificates', i, { score: e.target.value })}
                  placeholder='어학이면 점수'
                />
              </Field>
              <Field label='취득 년월'>
                <Input
                  type='month'
                  value={c.acquiredDate}
                  onChange={(e) => changeItem('certificates', i, { acquiredDate: e.target.value })}
                />
              </Field>
            </div>
          </ItemBox>
        ))}
      </Section>

      {/* 인턴·대외활동·교육 */}
      <Section
        title='인턴 · 대외활동 · 교육이수'
        onAdd={() => addItem('activities', NEW_ACTIVITY)}
        empty={form.activities.length === 0}
      >
        {form.activities.map((a, i) => (
          <ItemBox key={i} onRemove={() => removeItem('activities', i)}>
            <div className='grid gap-3 sm:grid-cols-4'>
              <Field label='구분'>
                <NativeSelect
                  className='w-full'
                  value={a.activityType}
                  onChange={(e) => changeItem('activities', i, { activityType: e.target.value })}
                >
                  {ACTIVITY_TYPES.map((v) => (
                    <NativeSelectOption key={v}>{v}</NativeSelectOption>
                  ))}
                </NativeSelect>
              </Field>
              <Field label='활동·기관명' error={errors[`activities.${i}.name`]} required>
                <Input
                  value={a.name}
                  onChange={(e) => changeItem('activities', i, { name: e.target.value })}
                  placeholder='예) LG CNS AM Inspire Camp'
                />
              </Field>
              <Field label='시작 년월'>
                <Input
                  type='month'
                  value={a.startDate}
                  onChange={(e) => changeItem('activities', i, { startDate: e.target.value })}
                />
              </Field>
              <Field label='종료 년월'>
                <Input
                  type='month'
                  value={a.endDate}
                  onChange={(e) => changeItem('activities', i, { endDate: e.target.value })}
                />
              </Field>
            </div>
            <Field label='활동 내용'>
              <Textarea
                className='min-h-20'
                value={a.description}
                onChange={(e) => changeItem('activities', i, { description: e.target.value })}
              />
            </Field>
          </ItemBox>
        ))}
      </Section>

      {/* 스킬·포트폴리오 */}
      <Section title='스킬 · 포트폴리오'>
        <Field label='기술 스택' error={errors.skills} required>
          <SkillInput value={form.skills} onChange={(v) => change('skills', v)} />
        </Field>
        <Field label='포트폴리오 링크' error={errors.portfolioUrl}>
          <Input
            value={form.portfolioUrl}
            onChange={(e) => change('portfolioUrl', e.target.value)}
            placeholder='예) https://github.com/아이디'
          />
        </Field>
      </Section>

      {/* 자기소개서 */}
      <Section title='자기소개서'>
        <Field
          label={`성장과정 · 지원동기 · 강점 (${form.coverLetter.length}/5000)`}
          error={errors.coverLetter}
          required
        >
          <Textarea
            className='min-h-56'
            value={form.coverLetter}
            onChange={(e) => change('coverLetter', e.target.value)}
          />
        </Field>
      </Section>

      <Label className='font-normal'>
        <Checkbox
          checked={form.isPublic}
          onCheckedChange={(checked) => change('isPublic', checked)}
        />
        채용담당자에게 이력서 공개 (AI 인재 추천에 사용)
      </Label>

      {serverError && <p className='text-sm text-destructive'>{serverError}</p>}

      <Button type='submit' size='lg' disabled={submitting}>
        {submitting ? '저장 중...' : submitLabel}
      </Button>
    </form>
  );
}

// 항목 묶음 (제목 + 추가 버튼)
function Section({
  title,
  desc,
  onAdd,
  empty,
  error,
  children
}: {
  title: string;
  desc?: string;
  onAdd?: () => void;
  empty?: boolean;
  error?: string;
  children?: React.ReactNode;
}) {
  return (
    <section className='flex flex-col gap-4 border-t pt-6'>
      <div className='flex items-center justify-between'>
        <div>
          <h2 className='text-lg font-semibold'>{title}</h2>
          {desc && <p className='text-xs text-muted-foreground'>{desc}</p>}
        </div>
        {onAdd && (
          <Button type='button' variant='outline' size='sm' onClick={onAdd}>
            + 추가
          </Button>
        )}
      </div>
      {empty && <p className='text-sm text-muted-foreground'>추가된 항목이 없어요.</p>}
      {children}
      {error && <span className='text-xs text-destructive'>{error}</span>}
    </section>
  );
}

// 목록의 한 줄 (삭제 버튼 포함)
function ItemBox({ onRemove, children }: { onRemove: () => void; children: React.ReactNode }) {
  return (
    <div className='flex flex-col gap-3 rounded-lg border p-4'>
      {children}
      <Button
        type='button'
        variant='ghost'
        size='sm'
        onClick={onRemove}
        className='self-end text-destructive'
      >
        삭제
      </Button>
    </div>
  );
}

function Field({
  label,
  error,
  required,
  children
}: {
  label: string;
  error?: string;
  required?: boolean;
  children: React.ReactNode;
}) {
  return (
    <div className='flex flex-col gap-1.5'>
      <Label>
        {label}
        {required && <span className='text-destructive'>*</span>}
      </Label>
      {children}
      {error && <span className='text-xs text-destructive'>{error}</span>}
    </div>
  );
}
