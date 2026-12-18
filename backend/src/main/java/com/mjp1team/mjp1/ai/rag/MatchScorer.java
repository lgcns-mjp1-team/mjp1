package com.mjp1team.mjp1.ai.rag;

import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Resume;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

// 이력서-채용공고 적합도 점수 (구직자 공고 추천, 채용담당자 인재 추천 공통)
public final class MatchScorer {

    static final double JOB_WEIGHT = 0.80;
    static final double CAREER_WEIGHT = 0.15;
    static final double LOCATION_WEIGHT = 0.05;
    static final double CAREER_ELIGIBLE_BONUS = 0.5;
    static final int CAREER_ELIGIBLE_MAX_GAP = 1;

    private MatchScorer() {
    }

    public static double score(Resume resume, JobPosting posting, Double similarityScore) {

        // 1. 벡터 유사도
        double vectorScore = similarityScore == null
                ? 0.0
                : Math.max(0.0, Math.min(1.0, similarityScore));

        // 2. 희망 직무와 공고의 직무 카테고리 비교
        String desiredJob = normalize(resume.getDesiredJob());
        String jobCategory = normalize(posting.getJobCategory());

        boolean categoryMatch = !jobCategory.isBlank()
                && !"기타".equals(jobCategory)
                && desiredJob.contains(jobCategory);

        double categoryScore = categoryMatch ? 1.0 : 0.0;

        // 3. 공고 요구 기술 중 이력서가 보유한 비율
        Set<String> resumeSkills = toSkillSet(resume.getSkills());
        Set<String> requiredSkills = toSkillSet(posting.getRequiredSkills());

        long matchedSkills = requiredSkills.stream()
                .filter(resumeSkills::contains)
                .count();

        double skillMatchScore = requiredSkills.isEmpty()
                ? 0.0
                : (double) matchedSkills / requiredSkills.size();

        // 4. 직무 및 기술 종합 적합도
        double jobScore = categoryScore * 0.4
                + skillMatchScore * 0.3
                + vectorScore * 0.3;

        // 5. 경력 적합도: 요구 경력 이상이면 만점, 부족하면 부족 연차만큼 감점
        int careerGap = Math.max(0, valueOf(posting.getMinCareerYears()) - valueOf(resume.getCareerYears()));
        double careerScore = 1.0 / (1.0 + careerGap);

        // 6. 지역 적합도
        String desiredLocation = resume.getDesiredLocation();
        double locationScore = desiredLocation == null
                || desiredLocation.isBlank()
                || "무관".equals(desiredLocation)
                || desiredLocation.equals(posting.getLocation())
                ? 1.0 : 0.0;

        // 7. 관련 직무 또는 일치하는 기술이 있으면 우선
        double relevanceBonus = categoryMatch || matchedSkills > 0 ? 1.0 : 0.0;

        // 8. 부족한 경력이 1년 이하면 지원 가능한 대상으로 우선
        double careerEligibleBonus = careerGap <= CAREER_ELIGIBLE_MAX_GAP ? CAREER_ELIGIBLE_BONUS : 0.0;

        return relevanceBonus
                + careerEligibleBonus
                + jobScore * JOB_WEIGHT
                + careerScore * CAREER_WEIGHT
                + locationScore * LOCATION_WEIGHT;
    }

    // 쉼표로 구분된 기술 스택을 소문자 Set 으로 변환
    public static Set<String> toSkillSet(String skills) {

        Set<String> result = new HashSet<>();

        if (skills == null || skills.isBlank()) {
            return result;
        }

        for (String skill : skills.split(",")) {
            String normalized = skill.trim().toLowerCase(Locale.ROOT);
            if (!normalized.isBlank()) {
                result.add(normalized);
            }
        }

        return result;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
    }

    private static int valueOf(Integer value) {
        return value == null ? 0 : value;
    }
}
