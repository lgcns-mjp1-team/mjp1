import { Button } from "@/components/ui/button";

// 입력칸 공통 모양
const inputClass = "w-full rounded-lg border px-3 py-2 text-sm";

export default function NewJobPostingPage() {
  return (
    <main className="mx-auto w-full max-w-2xl px-4 py-10">
      <h1 className="text-2xl font-semibold">채용공고 등록</h1>
      <p className="mb-8 text-sm text-gray-500">모집할 포지션의 정보를 입력해 주세요.</p>

      <form className="flex flex-col gap-5">
        {/* 1. 회사명 */}
        <div className="flex flex-col gap-1.5">
          <label htmlFor="companyName" className="text-sm font-medium">
            회사명
          </label>
          <input
            id="companyName"
            name="companyName"
            placeholder="예) 가나다소프트"
            className={inputClass}
          />
        </div>

        {/* 2. 공고 제목 */}
        <div className="flex flex-col gap-1.5">
          <label htmlFor="title" className="text-sm font-medium">
            공고 제목
          </label>
          <input
            id="title"
            name="title"
            placeholder="예) Spring Boot 백엔드 개발자"
            className={inputClass}
          />
        </div>

        {/* 3. 직무 */}
        <div className="flex flex-col gap-1.5">
          <label htmlFor="jobCategory" className="text-sm font-medium">
            직무
          </label>
          <select id="jobCategory" name="jobCategory" className={inputClass}>
            <option value="">선택하세요</option>
            <option value="백엔드">백엔드</option>
            <option value="프론트엔드">프론트엔드</option>
            <option value="풀스택">풀스택</option>
            <option value="데이터">데이터</option>
            <option value="AI">AI</option>
            <option value="기타">기타</option>
          </select>
        </div>

        {/* 4. 요구 기술 */}
        <div className="flex flex-col gap-1.5">
          <label htmlFor="requiredSkills" className="text-sm font-medium">
            요구 기술 (쉼표로 구분)
          </label>
          <input
            id="requiredSkills"
            name="requiredSkills"
            placeholder="예) Java, Spring Boot, JPA"
            className={inputClass}
          />
        </div>

        {/* 5. 최소 경력 */}
        <div className="flex flex-col gap-1.5">
          <label htmlFor="minCareerYears" className="text-sm font-medium">
            최소 경력 (년, 신입은 0)
          </label>
          <input
            id="minCareerYears"
            name="minCareerYears"
            type="number"
            min={0}
            max={30}
            className={inputClass}
          />
        </div>

        {/* 6. 근무 지역 */}
        <div className="flex flex-col gap-1.5">
          <label htmlFor="location" className="text-sm font-medium">
            근무 지역
          </label>
          <select id="location" name="location" className={inputClass}>
            <option value="">선택하세요</option>
            <option value="서울">서울</option>
            <option value="경기">경기</option>
            <option value="인천">인천</option>
            <option value="부산">부산</option>
            <option value="기타 지역">기타 지역</option>
            <option value="원격">원격</option>
          </select>
        </div>

        {/* 7. 마감일 */}
        <div className="flex flex-col gap-1.5">
          <label htmlFor="deadline" className="text-sm font-medium">
            마감일
          </label>
          <input id="deadline" name="deadline" type="date" className={inputClass} />
        </div>

        {/* 8. 상세 설명 */}
        <div className="flex flex-col gap-1.5">
          <label htmlFor="description" className="text-sm font-medium">
            상세 설명
          </label>
          <textarea
            id="description"
            name="description"
            rows={8}
            placeholder="담당 업무, 자격 요건, 우대 사항 등을 적어 주세요"
            className={inputClass}
          />
        </div>

        <Button type="submit" size="lg" className="self-end px-6">
          공고 등록
        </Button>
      </form>
    </main>
  );
}
