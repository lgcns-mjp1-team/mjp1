package com.mjp1team.mjp1.security;

import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.ApplicationStatus;
import com.mjp1team.mjp1.entity.CareerType;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import com.mjp1team.mjp1.repository.MemberRepository;
import com.mjp1team.mjp1.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.mjp1team.mjp1.config.ApplicationSeedRunner;
import com.mjp1team.mjp1.config.JobPostingSeedRunner;
import com.mjp1team.mjp1.config.ResumeSeedRunner;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = "rag.ingest-on-startup=false")
class AuthorizationTest {

    @MockitoBean ApplicationSeedRunner applicationSeedRunner;
    @MockitoBean JobPostingSeedRunner jobPostingSeedRunner;
    @MockitoBean ResumeSeedRunner resumeSeedRunner;

    @Autowired MockMvc mockMvc;
    @Autowired JwtTokenProvider jwtTokenProvider;
    @Autowired MemberRepository memberRepository;
    @Autowired ResumeRepository resumeRepository;
    @Autowired JobPostingRepository jobPostingRepository;
    @Autowired ApplicationRepository applicationRepository;

    Member seekerA, seekerB, recruiterA, recruiterB;
    Resume resumeA;
    JobPosting postingOfRecruiterA;
    Application applicationOfSeekerA;   // 구직자A → 채용담당자A 공고, 상태 APPLIED

    @BeforeEach
    void setUp() {
        // given: 구직자 2명, 채용담당자 2명, A의 이력서·A의 공고·A 구직자의 지원 1건
        seekerA = saveMember("seekerA", Role.SEEKER);
        seekerB = saveMember("seekerB", Role.SEEKER);
        recruiterA = saveMember("recruiterA", Role.RECRUITER);
        recruiterB = saveMember("recruiterB", Role.RECRUITER);

        resumeA = resumeRepository.save(Resume.builder()
                .member(seekerA).title("A 이력서").careerType(CareerType.NEW)
                .desiredJob("백엔드").skills("Java, Spring").coverLetter("자기소개")
                .careerYears(0).isPublic(true).build());

        postingOfRecruiterA = jobPostingRepository.save(JobPosting.builder()
                .recruiter(recruiterA).companyName("A사").title("백엔드 신입").jobCategory("백엔드")
                .requiredSkills("Java").minCareerYears(0).location("서울").description("설명")
                .deadline(LocalDate.now().plusDays(30)).build());

        applicationOfSeekerA = applicationRepository.save(Application.builder()
                .resume(resumeA).jobPosting(postingOfRecruiterA)
                .resumeTitle(resumeA.getTitle()).resumeSnapshot("{}").build());
    }

    // ---------- 1. 인증 ----------

    @Test
    @DisplayName("토큰이 없거나 위조된 토큰이면 보호된 API는 401 UNAUTHORIZED")
    void noToken_or_invalidToken_returns401() throws Exception {
        // when/then: 토큰 없음
        mockMvc.perform(get("/api/applications/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
        // when/then: 서명이 틀린 토큰
        mockMvc.perform(get("/api/members/me").header("Authorization", "Bearer fake.invalid.token"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- 2. 역할(Role) ----------

    @Test
    @DisplayName("구직자 토큰으로 채용담당자 전용 API(지원자 전체 목록·이력서 검색·상태 변경)를 호출하면 403")
    void seeker_callsRecruiterOnlyApis_returns403() throws Exception {
        String seekerToken = token(seekerA);

        mockMvc.perform(get("/api/applications/received").header("Authorization", seekerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));

        mockMvc.perform(get("/api/search/resumes").header("Authorization", seekerToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/applications/{id}/status", applicationOfSeekerA.getId())
                        .header("Authorization", seekerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PASSED\"}"))
                .andExpect(status().isForbidden());

        // then: 구직자가 눌러도 상태는 그대로
        assertThat(applicationRepository.findById(applicationOfSeekerA.getId()).orElseThrow().getStatus())
                .isEqualTo(ApplicationStatus.APPLIED);
    }

    // ---------- 3. 소유자 검증 (채용담당자끼리) ----------

    @Test
    @DisplayName("다른 채용담당자의 공고 지원자 목록을 조회하면 403 JOB_POSTING_FORBIDDEN")
    void recruiter_readsOthersApplicants_returns403() throws Exception {
        // given: 채용담당자B는 RECRUITER 역할은 맞지만 A의 공고 주인은 아니다
        mockMvc.perform(get("/api/job-postings/{id}/applications", postingOfRecruiterA.getId())
                        .header("Authorization", token(recruiterB)))
                // then
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("JOB_POSTING_FORBIDDEN"));
    }

    @Test
    @DisplayName("다른 채용담당자의 공고 지원자 상태를 변경하면 403, 상태는 바뀌지 않는다")
    void recruiter_changesOthersApplicantStatus_returns403() throws Exception {
        mockMvc.perform(patch("/api/applications/{id}/status", applicationOfSeekerA.getId())
                        .header("Authorization", token(recruiterB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("JOB_POSTING_FORBIDDEN"));

        assertThat(applicationRepository.findById(applicationOfSeekerA.getId()).orElseThrow().getStatus())
                .isEqualTo(ApplicationStatus.APPLIED);
    }

    // ---------- 4. 소유자 검증 (구직자끼리) ----------

    @Test
    @DisplayName("구직자B가 구직자A의 지원 내역을 조회·취소하려 하면 404(존재 여부도 숨김), A의 지원은 그대로")
    void seeker_accessesOthersApplication_returns404() throws Exception {
        String tokenB = token(seekerB);
        Long appId = applicationOfSeekerA.getId();

        mockMvc.perform(get("/api/applications/me/{id}", appId).header("Authorization", tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("APPLICATION_NOT_FOUND"));

        mockMvc.perform(delete("/api/applications/me/{id}", appId).header("Authorization", tokenB))
                .andExpect(status().isNotFound());

        // 내 지원 목록에도 A의 지원은 나오지 않는다
        mockMvc.perform(get("/api/applications/me").header("Authorization", tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));

        assertThat(applicationRepository.existsById(appId)).isTrue();
    }

    @Test
    @DisplayName("구직자B는 구직자A의 이력서를 볼 수 없다 (/api/resumes/{id}는 채용담당자 전용 → 403)")
    void seeker_readsOthersResume_returns403() throws Exception {
        // 구직자용 이력서 API는 /api/resumes/me 하나뿐이라 URL에 남의 id를 넣을 길이 없다.
        // 남의 id를 쓰는 /api/resumes/{id} 는 채용담당자만 열 수 있다.
        mockMvc.perform(get("/api/resumes/{id}", resumeA.getId()).header("Authorization", token(seekerB)))
                .andExpect(status().isForbidden());

        // /api/resumes/me 는 항상 "내 것"만: B는 이력서가 없으므로 A의 것이 아니라 404
        mockMvc.perform(get("/api/resumes/me").header("Authorization", token(seekerB)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("RESUME_NOT_FOUND"));
    }

    // ---------- 5. 상태 규칙 ----------

    @Test
    @DisplayName("이미 서류합격/불합격으로 결정된 지원을 다시 변경하면 409 APPLICATION_ALREADY_DECIDED")
    void changeStatus_alreadyDecided_returns409() throws Exception {
        // given: 이미 합격 처리된 지원
        applicationOfSeekerA.changeStatus(ApplicationStatus.PASSED);
        applicationRepository.saveAndFlush(applicationOfSeekerA);

        // when: 주인 채용담당자가 다시 불합격으로 바꾸려 함
        mockMvc.perform(patch("/api/applications/{id}/status", applicationOfSeekerA.getId())
                        .header("Authorization", token(recruiterA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\"}"))
                // then
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("APPLICATION_ALREADY_DECIDED"));
    }

    // ---------- 6. 정상 흐름 ----------

    @Test
    @DisplayName("채용담당자가 본인 공고의 지원자를 서류합격 처리하면 200, 상태가 PASSED로 바뀐다")
    void owner_changesStatus_returns200() throws Exception {
        mockMvc.perform(patch("/api/applications/{id}/status", applicationOfSeekerA.getId())
                        .header("Authorization", token(recruiterA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PASSED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertThat(applicationRepository.findById(applicationOfSeekerA.getId()).orElseThrow().getStatus())
                .isEqualTo(ApplicationStatus.PASSED);
    }

    // ---------- 헬퍼 ----------

    private Member saveMember(String prefix, Role role) {
        // 이메일을 매번 고유값으로 만들어 테스트끼리·시드 데이터와 충돌하지 않게 한다
        return memberRepository.save(Member.builder()
                .email(prefix + "-" + UUID.randomUUID() + "@test.com")
                .password("encoded-not-used").name(prefix).role(role).build());
    }

    private String token(Member m) {
        return "Bearer " + jwtTokenProvider.createAccessToken(m.getId(), m.getRole());
    }
}
