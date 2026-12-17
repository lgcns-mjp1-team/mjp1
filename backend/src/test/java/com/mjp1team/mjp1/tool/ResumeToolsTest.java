package com.mjp1team.mjp1.tool;

import com.mjp1team.mjp1.ai.tool.CurrentUserProvider;
import com.mjp1team.mjp1.ai.tool.ResumeTools;
import com.mjp1team.mjp1.ai.tool.dto.CertificateStat;
import com.mjp1team.mjp1.ai.tool.dto.CompetitionReport;
import com.mjp1team.mjp1.ai.tool.dto.MyApplications;
import com.mjp1team.mjp1.ai.tool.dto.MyResumeSummary;
import com.mjp1team.mjp1.ai.tool.dto.OwnerNotice;
import com.mjp1team.mjp1.ai.tool.dto.SkillStat;
import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.ApplicationStatus;
import com.mjp1team.mjp1.entity.CareerType;
import com.mjp1team.mjp1.entity.Certificate;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import com.mjp1team.mjp1.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.ai.tool.execution.DefaultToolCallResultConverter;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * ResumeTools 단위 테스트 (LLM·DB 없이 Mockito 로 레포지토리만 흉내 낸다)
 * - 권한(구직자만), 본인 데이터만, 소수 지원자 익명성 보호를 검증한다
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ResumeToolsTest {

    private static final Long ME = 1L;
    private static final Long POSTING_ID = 100L;

    @Mock CurrentUserProvider currentUserProvider;
    @Mock ResumeRepository resumeRepository;
    @Mock ApplicationRepository applicationRepository;

    @InjectMocks ResumeTools resumeTools;

    @BeforeEach
    void loginAsSeeker() {
        when(currentUserProvider.currentMemberId()).thenReturn(ME);
        when(currentUserProvider.is(Role.SEEKER)).thenReturn(true);
    }

    private void loginAsRecruiter() {
        when(currentUserProvider.is(Role.SEEKER)).thenReturn(false);
        when(currentUserProvider.is(Role.RECRUITER)).thenReturn(true);
    }

    // ===== 테스트용 엔티티 (엔티티 생성자가 막혀 있어 mock 으로 만든다) =====

    private static Resume resume(Long memberId, int careerYears, String skills) {
        Member member = mock(Member.class);
        when(member.getId()).thenReturn(memberId);
        Resume resume = mock(Resume.class);
        when(resume.getMember()).thenReturn(member);
        when(resume.getTitle()).thenReturn("이력서-" + memberId);
        when(resume.getCareerType()).thenReturn(careerYears == 0 ? CareerType.NEW : CareerType.EXPERIENCED);
        when(resume.getDesiredJob()).thenReturn("백엔드");
        when(resume.getCareerYears()).thenReturn(careerYears);
        when(resume.getSkills()).thenReturn(skills);
        return resume;
    }

    private static void certificates(Application application, String... names) {
        List<Certificate> list = java.util.Arrays.stream(names)
                .map(n -> new Certificate(n, null, null, null))
                .toList();
        Resume resume = application.getResume();
        when(resume.getCertificates()).thenReturn(list);
    }

    private static Application applicant(Long memberId, int careerYears, String skills) {
        Application application = mock(Application.class);
        Resume resume = resume(memberId, careerYears, skills);
        when(application.getResume()).thenReturn(resume);
        return application;
    }

    private static Application myApplication(Long postingId, String company, String title, ApplicationStatus status) {
        JobPosting posting = mock(JobPosting.class);
        when(posting.getId()).thenReturn(postingId);
        when(posting.getCompanyName()).thenReturn(company);
        when(posting.getTitle()).thenReturn(title);
        Application application = mock(Application.class);
        when(application.getJobPosting()).thenReturn(posting);
        when(application.getStatus()).thenReturn(status);
        return application;
    }

    // =====================================================================

    @Nested
    @DisplayName("analyzeCompetition - 경쟁 분석")
    class AnalyzeCompetition {

        @Test
        @DisplayName("다른 지원자가 3명 미만이면 통계는 빼고, 지원자 수·본인 지원 여부는 실제 값으로 준다")
        void fewApplicants_hidesStatsButKeepsCounts() {
            List<Application> rows = List.of(
                    applicant(ME, 1, "Java"),
                    applicant(2L, 3, "Java, Spring"),
                    applicant(3L, 5, "Kotlin"));
            when(applicationRepository.findApplicantsWithResume(POSTING_ID)).thenReturn(rows);

            CompetitionReport report = resumeTools.analyzeCompetition(POSTING_ID);

            assertThat(report.postingId()).isEqualTo(POSTING_ID);
            assertThat(report.totalApplicantCount()).isEqualTo(3);
            assertThat(report.appliedByMe()).isTrue();
            assertThat(report.otherApplicantCount()).isEqualTo(2);
            assertThat(report.avgCareerYears()).isNull();
            assertThat(report.topSkills()).isNull();
            assertThat(report.mySkillMissing()).isNull();
            assertThat(report.topCertificates()).isNull();
            assertThat(report.myCertificateMissing()).isNull();
            assertThat(report.message()).contains("3명 미만");

            // LLM 에 넘어가는 JSON 에는 통계 필드가 아예 없어야 한다 (0·빈 목록을 사실처럼 말하지 않게)
            String json = new DefaultToolCallResultConverter().convert(report, CompetitionReport.class);
            assertThat(json).contains("\"totalApplicantCount\":3", "\"appliedByMe\":true")
                    .doesNotContain("avgCareerYears", "topSkills", "mySkillMissing", "topCertificates", "myCertificateMissing");
        }

        @Test
        @DisplayName("지원자가 한 명도 없으면 0명 + 미지원으로 안내한다")
        void noApplicants() {
            List<Application> rows = List.of();
            when(applicationRepository.findApplicantsWithResume(POSTING_ID)).thenReturn(rows);

            CompetitionReport report = resumeTools.analyzeCompetition(POSTING_ID);

            assertThat(report.totalApplicantCount()).isZero();
            assertThat(report.appliedByMe()).isFalse();
            assertThat(report.otherApplicantCount()).isZero();
            assertThat(report.message()).isNotNull();
        }

        @Test
        @DisplayName("다른 지원자가 3명 이상이면 본인을 뺀 평균 경력·기술 비율·부족한 기술을 준다")
        void enoughApplicants_returnsStatsExcludingMe() {
            List<Application> rows = List.of(
                    applicant(ME, 10, "Java, Python"),           // 본인: 통계에서 빠져야 한다
                    applicant(2L, 1, "Java, Spring"),
                    applicant(3L, 2, "Java, Spring, Docker"),
                    applicant(4L, 3, "Java"));
            when(applicationRepository.findApplicantsWithResume(POSTING_ID)).thenReturn(rows);
            Resume mine = resume(ME, 10, "Java, Python");
            when(resumeRepository.findByMemberId(ME)).thenReturn(Optional.of(mine));

            CompetitionReport report = resumeTools.analyzeCompetition(POSTING_ID);

            assertThat(report.message()).isNull();
            assertThat(report.totalApplicantCount()).isEqualTo(4);
            assertThat(report.appliedByMe()).isTrue();
            assertThat(report.otherApplicantCount()).isEqualTo(3);
            assertThat(report.avgCareerYears()).isEqualTo(2.0);          // (1+2+3)/3, 본인 10년 제외
            assertThat(report.topSkills()).first().isEqualTo(new SkillStat("Java", 100));
            assertThat(report.topSkills()).contains(new SkillStat("Spring", 67), new SkillStat("Docker", 33));
            assertThat(report.topSkills()).extracting(SkillStat::skill).doesNotContain("Python");
            assertThat(report.mySkillMissing()).containsExactlyInAnyOrder("Spring", "Docker");
        }

        @Test
        @DisplayName("자격증도 본인을 뺀 보유 비율과 본인에게 없는 자격증을 준다 (한 사람 중복은 1번만)")
        void enoughApplicants_returnsCertificateStats() {
            Application me = applicant(ME, 0, "Java");
            Application a2 = applicant(2L, 1, "Java");
            Application a3 = applicant(3L, 2, "Java");
            Application a4 = applicant(4L, 3, "Java");
            certificates(me, "SQLD");
            certificates(a2, "정보처리기사", "SQLD", "SQLD");
            certificates(a3, "정보처리기사");
            certificates(a4, "정보처리기사", "TOEIC");
            when(applicationRepository.findApplicantsWithResume(POSTING_ID)).thenReturn(List.of(me, a2, a3, a4));
            Resume mine = me.getResume();
            when(resumeRepository.findByMemberId(ME)).thenReturn(Optional.of(mine));

            CompetitionReport report = resumeTools.analyzeCompetition(POSTING_ID);

            assertThat(report.topCertificates()).first().isEqualTo(new CertificateStat("정보처리기사", 100));
            assertThat(report.topCertificates()).contains(new CertificateStat("SQLD", 33), new CertificateStat("TOEIC", 33));
            assertThat(report.myCertificateMissing()).containsExactlyInAnyOrder("정보처리기사", "TOEIC");
        }

        @Test
        @DisplayName("지원 전인 공고도 분석할 수 있다 (appliedByMe=false, 전원이 통계 대상)")
        void notAppliedYet() {
            List<Application> rows = List.of(
                    applicant(2L, 1, "Java"),
                    applicant(3L, 2, "Java"),
                    applicant(4L, 3, "Java"));
            when(applicationRepository.findApplicantsWithResume(POSTING_ID)).thenReturn(rows);
            when(resumeRepository.findByMemberId(ME)).thenReturn(Optional.empty());

            CompetitionReport report = resumeTools.analyzeCompetition(POSTING_ID);

            assertThat(report.appliedByMe()).isFalse();
            assertThat(report.totalApplicantCount()).isEqualTo(3);
            assertThat(report.otherApplicantCount()).isEqualTo(3);
            assertThat(report.mySkillMissing()).containsExactly("Java");  // 이력서가 없으면 전부 부족
        }

        @Test
        @DisplayName("공고 ID가 없으면 조회하지 않는다")
        void nullPostingId() {
            CompetitionReport report = resumeTools.analyzeCompetition(null);

            assertThat(report.message()).contains("비어");
            verifyNoInteractions(applicationRepository);
        }

        @Test
        @DisplayName("채용담당자는 사용할 수 없다")
        void recruiterDenied() {
            loginAsRecruiter();

            CompetitionReport report = resumeTools.analyzeCompetition(POSTING_ID);

            assertThat(report.message()).contains("구직자만");
            verifyNoInteractions(applicationRepository);
        }
    }

    @Nested
    @DisplayName("getMyApplicationStatus - 지원 상태 1건")
    class GetMyApplicationStatus {

        @Test
        @DisplayName("본인이 지원한 공고면 회사·직무·상태를 notice 와 함께 준다")
        void myPosting() {
            List<Application> rows = List.of(
                    myApplication(POSTING_ID, "가나다소프트", "백엔드 개발자", ApplicationStatus.PASSED));
            when(applicationRepository.findMyApplications(ME)).thenReturn(rows);

            String result = resumeTools.getMyApplicationStatus(POSTING_ID);

            assertThat(result).startsWith(OwnerNotice.TEXT)
                    .contains("가나다소프트", "백엔드 개발자", "서류합격");
        }

        @Test
        @DisplayName("본인이 지원하지 않은 공고는 찾을 수 없다고 답한다 (남의 지원 내역 노출 방지)")
        void notMyPosting() {
            List<Application> rows = List.of(
                    myApplication(POSTING_ID, "가나다소프트", "백엔드 개발자", ApplicationStatus.APPLIED));
            when(applicationRepository.findMyApplications(ME)).thenReturn(rows);

            String result = resumeTools.getMyApplicationStatus(999L);

            assertThat(result).contains("999", "찾을 수 없습니다").doesNotContain("가나다소프트");
        }

        @Test
        @DisplayName("조회는 항상 로그인한 회원 ID로만 한다")
        void queriesOnlyCurrentMember() {
            when(applicationRepository.findMyApplications(anyLong())).thenReturn(List.of());

            resumeTools.getMyApplicationStatus(POSTING_ID);

            org.mockito.Mockito.verify(applicationRepository).findMyApplications(ME);
        }

        @Test
        @DisplayName("채용담당자는 사용할 수 없다")
        void recruiterDenied() {
            loginAsRecruiter();

            assertThat(resumeTools.getMyApplicationStatus(POSTING_ID)).contains("구직자만");
            verifyNoInteractions(applicationRepository);
        }
    }

    @Nested
    @DisplayName("getMyResume / getMyApplications")
    class MyData {

        @Test
        @DisplayName("이력서를 기술 목록으로 나눠 요약한다")
        void resumeSummary() {
            Resume mine = resume(ME, 0, "Java, Spring Boot ,  MariaDB");
            when(resumeRepository.findByMemberId(ME)).thenReturn(Optional.of(mine));

            MyResumeSummary summary = resumeTools.getMyResume();

            assertThat(summary.notice()).isEqualTo(OwnerNotice.TEXT);
            assertThat(summary.careerType()).isEqualTo("신입");
            assertThat(summary.skills()).containsExactly("Java", "Spring Boot", "MariaDB");
            assertThat(summary.message()).isNull();
        }

        @Test
        @DisplayName("이력서가 없으면 안내 문구를 준다")
        void resumeNotFound() {
            when(resumeRepository.findByMemberId(ME)).thenReturn(Optional.empty());

            assertThat(resumeTools.getMyResume().message()).isEqualTo("등록된 이력서가 없습니다.");
        }

        @Test
        @DisplayName("채용담당자는 내 이력서 조회를 쓸 수 없다")
        void resumeRecruiterDenied() {
            loginAsRecruiter();

            assertThat(resumeTools.getMyResume().message()).contains("구직자만");
            verifyNoInteractions(resumeRepository);
        }

        @Test
        @DisplayName("지원 목록을 상태 라벨과 함께 준다")
        void applications() {
            List<Application> rows = List.of(
                    myApplication(1L, "A사", "백엔드", ApplicationStatus.APPLIED),
                    myApplication(2L, "B사", "프론트", ApplicationStatus.REJECTED));
            when(applicationRepository.findMyApplications(ME)).thenReturn(rows);

            MyApplications result = resumeTools.getMyApplications();

            assertThat(result.notice()).isEqualTo(OwnerNotice.TEXT);
            assertThat(result.applications()).extracting("company", "status")
                    .containsExactly(
                            org.assertj.core.groups.Tuple.tuple("A사", "지원완료"),
                            org.assertj.core.groups.Tuple.tuple("B사", "불합격"));
        }

        @Test
        @DisplayName("채용담당자는 지원 목록 조회를 쓸 수 없다")
        void applicationsRecruiterDenied() {
            loginAsRecruiter();

            MyApplications result = resumeTools.getMyApplications();

            assertThat(result.notice()).isNull();
            assertThat(result.applications()).isEmpty();
            verifyNoInteractions(applicationRepository);
        }
    }
}
