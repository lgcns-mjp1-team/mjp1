'use client';

import { Button } from '@/components/ui/button';
import { NATIONWIDE, REGIONS, joinList, splitList } from '@/lib/form-options';

// 원격 근무: 전국과 같이 고를 수 있는 유일한 값
const REMOTE = '원격';

type Props = {
  value: string; // 저장되는 값: "서울, 경기" 처럼 쉼표로 이은 문자열
  onChange: (value: string) => void;
  multiple?: boolean; // true: 여러 개 선택(이력서), false: 하나만 선택(채용공고)
  max?: number; // 여러 개 선택일 때 최대 개수
  nationwide?: boolean; // "전국" 선택지 보이기 (기본: 여러 개 선택일 때만)
};

// 기존 값("서울 강남구", "서울 전체")도 앞부분 지역 이름으로 맞춰서 보여 준다
function toRegion(text: string): string | null {
  if (text.startsWith(NATIONWIDE)) return NATIONWIDE;
  return REGIONS.find((r) => text.startsWith(r)) ?? null;
}

// 근무 지역 선택: 지역 버튼을 눌러 켜고 끈다
// 사용 예) 이력서: <RegionSelect value={...} onChange={...} multiple />
//         공고:   <RegionSelect value={...} onChange={...} multiple nationwide={false} />
export function RegionSelect({
  value,
  onChange,
  multiple = false,
  max = 5,
  nationwide = multiple
}: Props) {
  const options = nationwide ? [NATIONWIDE, ...REGIONS] : REGIONS;
  const selected = [
    ...new Set(
      splitList(value)
        .map(toRegion)
        .filter((r): r is string => r !== null)
    )
  ];

  function toggle(region: string) {
    let next: string[];
    if (!multiple) {
      next = selected.includes(region) ? [] : [region]; // 하나만: 누른 것으로 바꾸기
    } else if (selected.includes(region)) {
      next = selected.filter((r) => r !== region); // 이미 선택 → 해제
    } else if (region === NATIONWIDE) {
      // 전국을 고르면 다른 지역은 해제 (원격은 같이 둘 수 있음)
      next = [NATIONWIDE, ...selected.filter((r) => r === REMOTE)];
    } else if (region === REMOTE) {
      next = [...selected, REMOTE]; // 원격은 전국과도 같이 고를 수 있음
      if (next.length > max) return;
    } else {
      // 시·도를 고르면 전국은 해제
      next = [...selected.filter((r) => r !== NATIONWIDE), region];
      if (next.length > max) return; // 최대 개수 넘으면 무시
    }
    onChange(joinList(next));
  }

  return (
    <div className='flex flex-col gap-2'>
      <div className='flex flex-wrap gap-2'>
        {options.map((region) => (
          <Button
            key={region}
            type='button'
            size='sm'
            variant={selected.includes(region) ? 'default' : 'outline'}
            onClick={() => toggle(region)}
          >
            {region}
          </Button>
        ))}
      </div>
      {multiple && (
        <p className='text-xs text-muted-foreground'>
          최대 {max}개까지 선택할 수 있어요.
          {nationwide && ' 전국을 고르면 다른 지역은 해제돼요(원격은 같이 선택 가능).'}
        </p>
      )}
    </div>
  );
}
