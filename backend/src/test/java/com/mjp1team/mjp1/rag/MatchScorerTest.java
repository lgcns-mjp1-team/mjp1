package com.mjp1team.mjp1.rag;

import com.mjp1team.mjp1.ai.rag.MatchScorer;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Resume;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MatchScorerTest {

    private static Resume resume(String desiredJob, String skills, Integer careerYears, String location) {
        Resume resume = mock(Resume.class);
        when(resume.getDesiredJob()).thenReturn(desiredJob);
        when(resume.getSkills()).thenReturn(skills);
        when(resume.getCareerYears()).thenReturn(careerYears);
        when(resume.getDesiredLocation()).thenReturn(location);
        return resume;
    }

    private static JobPosting posting(String category, String skills, Integer minCareerYears, String location) {
        JobPosting posting = mock(JobPosting.class);
        when(posting.getJobCategory()).thenReturn(category);
        when(posting.getRequiredSkills()).thenReturn(skills);
        when(posting.getMinCareerYears()).thenReturn(minCareerYears);
        when(posting.getLocation()).thenReturn(location);
        return posting;
    }

    @Test
    @DisplayName("완전 일치하면 관련성 1 + 경력 적격 0.5 + 직무 0.80 + 경력 0.15 + 지역 0.05 = 2.5")
    void perfectMatch() {
        double score = MatchScorer.score(
                resume("백엔드", "Java, Spring", 3, "서울"),
                posting("백엔드", "java,spring", 3, "서울"),
                1.0);

        assertThat(score).isCloseTo(2.5, within(1e-9));
    }

    @Test
    @DisplayName("경력 5년 부족이면 경력 점수 1/6 만 반영된다 (0.15 가중치)")
    void careerGap() {
        JobPosting posting = posting("백엔드", "Java", 5, "서울");

        double enough = MatchScorer.score(resume("백엔드", "Java", 5, "서울"), posting, 0.5);
        double lacking = MatchScorer.score(resume("백엔드", "Java", 0, "서울"), posting, 0.5);

        assertThat(enough - lacking).isCloseTo(0.5 + 0.15 * (1 - 1.0 / 6), within(1e-9));
    }

    @Test
    @DisplayName("1년 부족은 적격 보너스를 받아 기술이 더 맞는 5년 부족 공고보다 앞선다")
    void careerEligibleFirst() {
        Resume newbie = resume("백엔드", "Java, Spring Boot, JPA, MariaDB", 0, "서울");

        double fiveYears = MatchScorer.score(newbie, posting("백엔드", "Java, Spring Boot, JPA, MariaDB", 5, "부산"), 0.5);
        double oneYear = MatchScorer.score(newbie, posting("백엔드", "Kotlin, Spring Boot, JPA, Redis", 1, "인천"), 0.5);
        double twoYears = MatchScorer.score(newbie, posting("백엔드", "Kotlin, Spring Boot, JPA, Redis", 2, "인천"), 0.5);

        assertThat(oneYear).isGreaterThan(fiveYears);
        assertThat(twoYears).isLessThan(fiveYears);
    }

    @Test
    @DisplayName("요구 경력보다 많아도 감점하지 않는다")
    void overQualifiedNotPenalized() {
        JobPosting posting = posting("백엔드", "Java", 1, "서울");

        double exact = MatchScorer.score(resume("백엔드", "Java", 1, "서울"), posting, 0.5);
        double over = MatchScorer.score(resume("백엔드", "Java", 10, "서울"), posting, 0.5);

        assertThat(over).isEqualTo(exact);
    }

    @Test
    @DisplayName("희망 지역이 무관이면 만점, 다르면 0.05 차이")
    void location() {
        JobPosting posting = posting("백엔드", "Java", 0, "서울");

        double any = MatchScorer.score(resume("백엔드", "Java", 0, "무관"), posting, 0.5);
        double same = MatchScorer.score(resume("백엔드", "Java", 0, "서울"), posting, 0.5);
        double other = MatchScorer.score(resume("백엔드", "Java", 0, "부산"), posting, 0.5);

        assertThat(any).isEqualTo(same);
        assertThat(same - other).isCloseTo(0.05, within(1e-9));
    }

    @Test
    @DisplayName("직무도 기술도 맞지 않으면 관련성 보너스가 없어 1점 미만이다")
    void irrelevant() {
        double score = MatchScorer.score(
                resume("프론트엔드", "React", 0, "서울"),
                posting("백엔드", "Java", 0, "서울"),
                0.9);

        assertThat(score).isLessThan(1.0);
    }

    @Test
    @DisplayName("값이 비어 있어도 예외 없이 계산한다")
    void nullSafe() {
        double score = MatchScorer.score(
                resume(null, null, null, null),
                posting(null, null, null, null),
                null);

        assertThat(score).isCloseTo(0.70, within(1e-9));
    }
}
