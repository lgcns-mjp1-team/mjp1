package com.mjp1team.mjp1.rag;

import com.mjp1team.mjp1.ai.rag.JobRagService;
import com.mjp1team.mjp1.ai.rag.dto.JobRecommendationResponse;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import com.mjp1team.mjp1.repository.ResumeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class JobRagServiceTest {

    @Autowired
    private JobRagService jobRagService;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private JobPostingRepository jobPostingRepository;

    // RAG 챗봇 응답 테스트
    @Test
    void askTest() {

        String question = """
            저는 Java와 Spring Boot를 사용할 수 있고
            경력은 2년입니다.
            적합한 채용공고를 추천해주세요.
            """;

        System.out.println("===== 사용자 질문 =====");
        System.out.println(question);

        // RAG 검색 근거 확인
        System.out.println("===== RAG 검색 근거 =====");

        jobRagService.search(question, 12, null, null)
                .forEach(document -> {
                    System.out.println("--------------------------");
                    System.out.println(document.getText());
                });

        // AI 답변 생성
        String answer = jobRagService.ask(question);

        System.out.println("===== AI 답변 =====");
        System.out.println(answer);

        assertNotNull(answer);
        assertFalse(answer.isBlank());
    }

    // 실제 이력서 기반 채용공고 추천 테스트
    @Test
    @Transactional
    void recommendTest() {

        List<Resume> resumes = resumeRepository.findAll();

        assertFalse(resumes.isEmpty(),
                "DB에 등록된 이력서가 없습니다.");

        // 모집 중인 채용공고 조회
        List<JobPosting> postings = jobPostingRepository.findAll()
                .stream()
                .filter(JobPosting::isOpen)
                .toList();

        // 조건에 맞는 공고가 4개 이상인 이력서 선택
        Resume resume = resumes.stream()
                .filter(r -> postings.stream()
                        .filter(p -> p.getMinCareerYears()
                                <= r.getCareerYears())
                        .filter(p -> matchesLocation(r, p))
                        .count() >= 1)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "추천 가능한 공고가 있는 이력서가 없습니다."));

        System.out.println("===== 이력서 정보 =====");
        System.out.println("이력서 제목: " + resume.getTitle());
        System.out.println("희망 직무: " + resume.getDesiredJob());
        System.out.println("보유 기술: " + resume.getSkills());
        System.out.println("경력: " + resume.getCareerYears() + "년");
        System.out.println("희망 지역: " + resume.getDesiredLocation());

        // 이력서 기반 채용공고 추천
        List<JobRecommendationResponse> results =
                jobRagService.recommend(resume.getMember().getId());

        assertNotNull(results);

        System.out.println("\n===== AI 채용공고 추천 결과 =====");
        System.out.println("추천 공고 수: " + results.size());

        for (JobRecommendationResponse result : results) {

            System.out.println("--------------------------");
            System.out.println("공고 ID: " + result.jobPostingId());
            System.out.println("회사명: " + result.companyName());
            System.out.println("직무: " + result.title());
            System.out.println("요구 기술: " + result.requiredSkills());
            System.out.println("최소 경력: " + result.minCareerYears());
            System.out.println("근무 지역: " + result.location());
            System.out.println("마감일: " + result.deadline());
            System.out.println("추천 이유: " + result.recommendationReason());

            // 모집 중인 실제 공고인지 검증
            JobPosting posting = jobPostingRepository
                    .findById(result.jobPostingId())
                    .orElseThrow();

            assertTrue(posting.isOpen());


            // 유사도 및 추천 이유 검증
            assertNotNull(result.recommendationReason());
            assertFalse(result.recommendationReason().isBlank());
        }

        // 추천 결과 4개 검증
        assertEquals(4, results.size());

        // 중복 공고 검증
        assertEquals(results.size(),
                results.stream()
                        .map(JobRecommendationResponse::jobPostingId)
                        .distinct()
                        .count());
    }

    // 희망 근무 지역 조건 확인
    private boolean matchesLocation(Resume resume, JobPosting posting) {

        String location = resume.getDesiredLocation();

        return location == null
                || location.isBlank()
                || location.equals("무관")
                || location.equals(posting.getLocation());
    }
}