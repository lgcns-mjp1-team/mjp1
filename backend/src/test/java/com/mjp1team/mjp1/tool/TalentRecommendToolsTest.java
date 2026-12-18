package com.mjp1team.mjp1.tool;

import com.mjp1team.mjp1.ai.rag.TalentRagService;
import com.mjp1team.mjp1.ai.rag.dto.TalentRecommendation;
import com.mjp1team.mjp1.ai.tool.CurrentUserProvider;
import com.mjp1team.mjp1.ai.tool.TalentRecommendTools;
import com.mjp1team.mjp1.ai.tool.dto.RecommendedTalent;
import com.mjp1team.mjp1.ai.tool.dto.RecruiterPosting;
import com.mjp1team.mjp1.ai.tool.dto.TalentCard;
import com.mjp1team.mjp1.ai.tool.dto.ToolResult;
import com.mjp1team.mjp1.entity.Certificate;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TalentRecommendToolsTest {

    private static final Long ME = 10L;
    private static final Long OTHER = 20L;

    @Mock CurrentUserProvider currentUserProvider;
    @Mock JobPostingRepository jobPostingRepository;
    @Mock TalentRagService talentRagService;
    @Mock ApplicationRepository applicationRepository;

    @InjectMocks TalentRecommendTools tools;

    private List<TalentCard> cards;
    private ToolContext toolContext;

    @BeforeEach
    void loginAsRecruiter() {
        when(currentUserProvider.currentMemberId()).thenReturn(ME);
        when(currentUserProvider.is(Role.RECRUITER)).thenReturn(true);
        cards = new ArrayList<>();
        toolContext = new ToolContext(Map.of(TalentRecommendTools.FOUND_TALENTS, cards));
    }

    private static Member member(Long id, String name) {
        Member member = mock(Member.class);
        when(member.getId()).thenReturn(id);
        when(member.getName()).thenReturn(name);
        return member;
    }

    private static JobPosting posting(Long id, Long ownerId, boolean open) {
        return posting(id, ownerId, open, "공고 " + id);
    }

    private static JobPosting posting(Long id, Long ownerId, boolean open, String title) {
        JobPosting posting = mock(JobPosting.class);
        Member owner = member(ownerId, "담당자");
        when(posting.getId()).thenReturn(id);
        when(posting.getRecruiter()).thenReturn(owner);
        when(posting.getTitle()).thenReturn(title);
        when(posting.isOpen()).thenReturn(open);
        return posting;
    }

    private void givenMyPostings(JobPosting... postings) {
        when(jobPostingRepository.findByRecruiterId(eq(ME), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(postings)));
    }

    private Resume anyResume() {
        Resume resume = mock(Resume.class);
        Member seeker = member(99L, "홍길동");
        when(resume.getId()).thenReturn(5L);
        when(resume.getMember()).thenReturn(seeker);
        when(resume.getCertificates()).thenReturn(List.of());
        return resume;
    }

    @Test
    @DisplayName("LLM 결과에는 이름·이메일을 빼고, 화면 카드에는 실명·이메일·지원 여부를 담는다")
    void recommend_success() {
        JobPosting mine = posting(1L, ME, true);
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(mine));

        Certificate certificate = mock(Certificate.class);
        when(certificate.getName()).thenReturn("SQLD");
        Resume resume = mock(Resume.class);
        Member seeker = member(99L, "홍길동");
        when(seeker.getEmail()).thenReturn("hong@test.com");
        when(resume.getId()).thenReturn(5L);
        when(resume.getMember()).thenReturn(seeker);
        when(resume.getTitle()).thenReturn("백엔드 이력서");
        when(resume.getDesiredJob()).thenReturn("백엔드");
        when(resume.getCareerYears()).thenReturn(2);
        when(resume.getSkills()).thenReturn("Java, Spring");
        when(resume.getCertificates()).thenReturn(List.of(certificate));
        when(resume.getDesiredLocation()).thenReturn("서울");
        Resume other = mock(Resume.class);
        Member otherSeeker = member(98L, "김영희");
        when(otherSeeker.getEmail()).thenReturn("kim@test.com");
        when(other.getId()).thenReturn(6L);
        when(other.getMember()).thenReturn(otherSeeker);
        when(other.getCertificates()).thenReturn(List.of());
        when(talentRagService.recommend(mine)).thenReturn(List.of(
                new TalentRecommendation(resume, "Java·Spring 보유"),
                new TalentRecommendation(other, "관련 기술 일부 보유")));
        when(applicationRepository.existsByResumeIdAndJobPostingId(5L, 1L)).thenReturn(true);
        when(applicationRepository.existsByResumeIdAndJobPostingId(6L, 1L)).thenReturn(false);

        ToolResult<RecommendedTalent> result = tools.recommendTalentsForPosting(1L, null, toolContext);

        assertThat(result.message()).isNull();
        RecommendedTalent talent = result.items().get(0);
        assertThat(talent.skills()).containsExactly("Java", "Spring");
        assertThat(talent.certificates()).containsExactly("SQLD");
        assertThat(talent.recommendationReason()).isEqualTo("Java·Spring 보유");
        assertThat(result.items()).extracting(RecommendedTalent::applied).containsExactly("O", "X");
        assertThat(result.items().toString()).doesNotContain("홍길동", "hong@test.com");

        assertThat(cards).extracting(TalentCard::resumeId, TalentCard::name, TalentCard::email, TalentCard::applied)
                .containsExactly(
                        tuple(5L, "홍길동", "hong@test.com", "O"),
                        tuple(6L, "김영희", "kim@test.com", "X"));
        assertThat(cards.get(0).recommendationReason()).isEqualTo("Java·Spring 보유");
    }

    @Test
    @DisplayName("다른 담당자의 공고나 없는 공고는 추천하지 않는다")
    void recommend_notOwner() {
        JobPosting others = posting(2L, OTHER, true);
        when(jobPostingRepository.findById(2L)).thenReturn(Optional.of(others));
        when(jobPostingRepository.findById(3L)).thenReturn(Optional.empty());

        assertThat(tools.recommendTalentsForPosting(2L, null, toolContext).message()).contains("찾지 못했습니다");
        assertThat(tools.recommendTalentsForPosting(3L, null, toolContext).message()).contains("찾지 못했습니다");
        verifyNoInteractions(talentRagService);
    }

    @Test
    @DisplayName("추천 결과가 없으면 안내 문구를 돌려준다")
    void recommend_empty() {
        JobPosting mine = posting(1L, ME, true);
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(mine));
        when(talentRagService.recommend(mine)).thenReturn(List.of());

        assertThat(tools.recommendTalentsForPosting(1L, null, toolContext).message()).contains("공개 이력서가 없습니다");
    }

    @Test
    @DisplayName("구직자는 인재 추천과 공고 목록을 쓸 수 없다")
    void seekerDenied() {
        when(currentUserProvider.is(Role.RECRUITER)).thenReturn(false);

        assertThat(tools.recommendTalentsForPosting(1L, null, toolContext).message()).contains("채용담당자 전용");
        assertThat(tools.getMyJobPostings().message()).contains("채용담당자 전용");
        verifyNoInteractions(jobPostingRepository, talentRagService);
    }

    @Test
    @DisplayName("내 공고 목록은 모집 중인 공고가 먼저 온다")
    void myPostings_openFirst() {
        JobPosting closed = posting(1L, ME, false);
        JobPosting open = posting(2L, ME, true);
        when(jobPostingRepository.findByRecruiterId(eq(ME), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(closed, open)));

        ToolResult<RecruiterPosting> result = tools.getMyJobPostings();

        assertThat(result.items()).extracting(RecruiterPosting::jobPostingId).containsExactly(2L, 1L);
    }

    @Test
    @DisplayName("등록한 공고가 없으면 안내 문구를 돌려준다")
    void myPostings_empty() {
        when(jobPostingRepository.findByRecruiterId(eq(ME), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        assertThat(tools.getMyJobPostings().message()).contains("등록한 채용공고가 없습니다");
    }

    @Test
    @DisplayName("공고 제목 일부로 본인 공고를 찾아 추천한다")
    void recommend_byTitle() {
        JobPosting web = posting(35L, ME, true, "풀스택 웹 개발자 (신입)");
        JobPosting next = posting(11L, ME, true, "풀스택 개발자 (Next.js + Node)");
        givenMyPostings(web, next);
        Resume resume = anyResume();
        when(talentRagService.recommend(web)).thenReturn(List.of(new TalentRecommendation(resume, "Java 보유")));

        ToolResult<RecommendedTalent> result = tools.recommendTalentsForPosting(null, "풀스택 웹 개발자", toolContext);

        assertThat(result.items()).hasSize(1);
        assertThat(cards).hasSize(1);
    }

    @Test
    @DisplayName("잘못된 ID 와 제목이 함께 오면 제목으로 다시 찾는다")
    void recommend_wrongIdFallsBackToTitle() {
        JobPosting others = posting(1L, OTHER, true);
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(others));
        JobPosting web = posting(35L, ME, true, "풀스택 웹 개발자 (신입)");
        givenMyPostings(web);
        Resume resume = anyResume();
        when(talentRagService.recommend(web)).thenReturn(List.of(new TalentRecommendation(resume, "Java 보유")));

        assertThat(tools.recommendTalentsForPosting(1L, "풀스택 웹 개발자 (신입)", toolContext).items()).hasSize(1);
    }

    @Test
    @DisplayName("제목에 맞는 공고가 여러 개거나 없으면 후보 제목을 돌려준다")
    void recommend_byTitle_ambiguousOrNone() {
        givenMyPostings(posting(35L, ME, true, "풀스택 웹 개발자 (신입)"),
                posting(11L, ME, true, "풀스택 개발자 (Next.js + Node)"));

        assertThat(tools.recommendTalentsForPosting(null, "풀스택", toolContext).message())
                .contains("하나로 정할 수 없습니다", "풀스택 웹 개발자 (신입)", "풀스택 개발자 (Next.js + Node)");
        assertThat(tools.recommendTalentsForPosting(null, "데이터 분석가", toolContext).message())
                .contains("하나로 정할 수 없습니다", "풀스택 웹 개발자 (신입)");
        verifyNoInteractions(talentRagService);
    }

    @Test
    @DisplayName("다른 담당자의 공고는 제목이 같아도 찾지 않는다")
    void recommend_byTitle_onlyMine() {
        givenMyPostings();

        assertThat(tools.recommendTalentsForPosting(null, "풀스택 웹 개발자", toolContext).message())
                .contains("하나로 정할 수 없습니다");
        verifyNoInteractions(talentRagService);
    }

    @Test
    @DisplayName("한 요청에서 이미 추천했으면 다른 공고는 추천하지 않는다")
    void recommend_oncePerRequest() {
        JobPosting first = posting(1L, ME, true);
        JobPosting second = posting(2L, ME, true);
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(first));
        when(jobPostingRepository.findById(2L)).thenReturn(Optional.of(second));
        Resume resume = anyResume();
        when(talentRagService.recommend(first)).thenReturn(List.of(new TalentRecommendation(resume, "Java 보유")));

        assertThat(tools.recommendTalentsForPosting(1L, null, toolContext).items()).hasSize(1);
        assertThat(tools.recommendTalentsForPosting(2L, null, toolContext).message()).contains("한 번에 한 공고만");

        assertThat(cards).hasSize(1);
        verify(talentRagService, never()).recommend(second);
    }

    private ToolContext contextWithMessage(String message) {
        return new ToolContext(Map.of(TalentRecommendTools.FOUND_TALENTS, cards,
                TalentRecommendTools.USER_MESSAGE, message));
    }

    @Test
    @DisplayName("공고를 고르지 않았는데 모집 중 공고가 여러 개면 추천하지 않고 되묻는다")
    void recommend_notChosen_asksBack() {
        JobPosting ai = posting(50L, ME, true, "AI 서비스 백엔드 개발자 (Spring AI)");
        JobPosting web = posting(35L, ME, true, "풀스택 웹 개발자 (신입)");
        when(jobPostingRepository.findById(50L)).thenReturn(Optional.of(ai));
        givenMyPostings(ai, web);

        String message = tools.recommendTalentsForPosting(50L, null,
                contextWithMessage("내 채용공고에 적합한 인재를 추천해 줘.")).message();

        assertThat(message).contains("어느 공고 기준으로", "1. AI 서비스 백엔드 개발자 (Spring AI)", "2. 풀스택 웹 개발자 (신입)");
        verifyNoInteractions(talentRagService);
    }

    @Test
    @DisplayName("번호나 공고 제목을 말했으면 추천한다")
    void recommend_chosen() {
        JobPosting ai = posting(50L, ME, true, "AI 서비스 백엔드 개발자 (Spring AI)");
        JobPosting web = posting(35L, ME, true, "풀스택 웹 개발자 (신입)");
        when(jobPostingRepository.findById(50L)).thenReturn(Optional.of(ai));
        givenMyPostings(ai, web);
        Resume resume = anyResume();
        when(talentRagService.recommend(any(JobPosting.class)))
                .thenReturn(List.of(new TalentRecommendation(resume, "Java 보유")));

        assertThat(tools.recommendTalentsForPosting(50L, null, contextWithMessage("1번")).items()).hasSize(1);
        cards.clear();
        assertThat(tools.recommendTalentsForPosting(null, "풀스택 웹 개발자",
                contextWithMessage("풀스택 웹 개발자 추천해줘")).items()).hasSize(1);
    }

    @Test
    @DisplayName("모집 중 공고가 1개면 공고를 말하지 않아도 바로 추천한다")
    void recommend_singleOpenPosting() {
        JobPosting ai = posting(50L, ME, true, "AI 서비스 백엔드 개발자 (Spring AI)");
        when(jobPostingRepository.findById(50L)).thenReturn(Optional.of(ai));
        givenMyPostings(ai, posting(35L, ME, false, "풀스택 웹 개발자 (신입)"));
        Resume resume = anyResume();
        when(talentRagService.recommend(ai)).thenReturn(List.of(new TalentRecommendation(resume, "Java 보유")));

        assertThat(tools.recommendTalentsForPosting(50L, null,
                contextWithMessage("내 채용공고에 적합한 인재를 추천해 줘.")).items()).hasSize(1);
    }
}
