'use client';

import { useState } from 'react';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { SKILLS, joinList, splitList } from '@/lib/form-options';

type Props = {
  value: string; // 저장되는 값: "Java, Spring Boot" 처럼 쉼표로 이은 문자열
  onChange: (value: string) => void;
  placeholder?: string;
};

// 기술 스택 입력: 글자를 치면 목록에서 추천, 고르면 칩으로 쌓인다
// 목록에 없는 기술은 Enter 로 직접 추가할 수 있다
// 사용 예) <SkillInput value={form.skills} onChange={(v) => change('skills', v)} />
export function SkillInput({
  value,
  onChange,
  placeholder = '기술을 입력하세요 (예: Spring)'
}: Props) {
  const [text, setText] = useState('');
  const [open, setOpen] = useState(false);
  const selected = splitList(value);

  // 입력한 글자가 들어간 기술 중 아직 안 고른 것 8개까지
  const keyword = text.trim().toLowerCase();
  const suggestions = keyword
    ? SKILLS.filter((s) => s.toLowerCase().includes(keyword) && !selected.includes(s)).slice(0, 8)
    : [];

  function add(skill: string) {
    const name = skill.trim();
    // 대소문자만 다른 중복은 막는다 (java / Java)
    if (name && !selected.some((s) => s.toLowerCase() === name.toLowerCase())) {
      onChange(joinList([...selected, name]));
    }
    setText('');
  }

  function remove(skill: string) {
    onChange(joinList(selected.filter((s) => s !== skill)));
  }

  function handleKeyDown(e: React.KeyboardEvent<HTMLInputElement>) {
    if (e.nativeEvent.isComposing) return; // 한글 조합 중 Enter 는 무시
    if (e.key === 'Enter' || e.key === ',') {
      e.preventDefault(); // 폼 제출 막기
      // 추천이 있으면 첫 번째 추천, 없으면 입력한 그대로 추가
      add(suggestions[0] ?? text);
    } else if (e.key === 'Backspace' && !text && selected.length > 0) {
      remove(selected[selected.length - 1]); // 빈 칸에서 지우기 → 마지막 칩 삭제
    }
  }

  return (
    <div className='flex flex-col gap-2'>
      {selected.length > 0 && (
        <div className='flex flex-wrap gap-1.5'>
          {selected.map((skill) => (
            <Badge key={skill} variant='secondary' className='gap-1'>
              {skill}
              <button
                type='button'
                aria-label={`${skill} 삭제`}
                className='text-muted-foreground hover:text-foreground'
                onClick={() => remove(skill)}
              >
                ×
              </button>
            </Badge>
          ))}
        </div>
      )}

      <div className='relative'>
        <Input
          value={text}
          placeholder={placeholder}
          onChange={(e) => {
            setText(e.target.value);
            setOpen(true);
          }}
          onKeyDown={handleKeyDown}
          onFocus={() => setOpen(true)}
          onBlur={() => setOpen(false)}
        />
        {open && suggestions.length > 0 && (
          <ul className='absolute z-10 mt-1 w-full overflow-hidden rounded-md border bg-popover text-sm shadow-md'>
            {suggestions.map((s) => (
              <li key={s}>
                <button
                  type='button'
                  className='w-full px-3 py-2 text-left hover:bg-muted'
                  // onMouseDown: 입력칸 blur 보다 먼저 실행되게
                  onMouseDown={(e) => {
                    e.preventDefault();
                    add(s);
                  }}
                >
                  {s}
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
      <p className='text-xs text-muted-foreground'>
        목록에서 고르거나, 목록에 없는 기술은 입력 후 Enter 로 추가하세요.
      </p>
    </div>
  );
}
