package com.mjp1team.mjp1.tool;

import com.mjp1team.mjp1.ai.tool.CurrentUserProvider;
import com.mjp1team.mjp1.ai.tool.TalentRecommendTools;
import com.mjp1team.mjp1.ai.tool.TalentSearchTools;
import com.mjp1team.mjp1.ai.tool.dto.TalentCard;
import com.mjp1team.mjp1.ai.tool.dto.TalentSummary;
import com.mjp1team.mjp1.ai.tool.dto.ToolResult;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.ResumeSearchRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TalentSearchToolsTest {

    @Mock CurrentUserProvider currentUserProvider;
    @Mock ResumeSearchRepository resumeSearchRepository;

    @InjectMocks TalentSearchTools tools;

    private List<TalentCard> cards;
    private ToolContext toolContext;

    @BeforeEach
    void loginAsRecruiter() {
        when(currentUserProvider.currentMemberId()).thenReturn(10L);
        when(currentUserProvider.is(Role.RECRUITER)).thenReturn(true);
        cards = new ArrayList<>();
        toolContext = new ToolContext(Map.of(TalentRecommendTools.FOUND_TALENTS, cards));
    }

    private static Resume resume(Long id, String name, String email, String title) {
        Member member = mock(Member.class);
        when(member.getName()).thenReturn(name);
        when(member.getEmail()).thenReturn(email);
        Resume resume = mock(Resume.class);
        when(resume.getId()).thenReturn(id);
        when(resume.getMember()).thenReturn(member);
        when(resume.getTitle()).thenReturn(title);
        when(resume.getDesiredJob()).thenReturn("백엔드 개발자");
        when(resume.getCareerYears()).thenReturn(8);
        when(resume.getSkills()).thenReturn("Java, Spring Boot");
        return resume;
    }

    @Test
    @DisplayName("검색 결과는 LLM 에는 가린 이름으로, 카드에는 실명·이메일로 담는다")
    void search_collectsCards() {
        Resume resume = resume(7L, "구민수", "koo@test.com", "8년차 백엔드 개발자");
        when(resumeSearchRepository.searchPublicResumes(isNull(), eq("Java"), eq(2), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(resume)));

        ToolResult<TalentSummary> result = tools.searchTalents("Java", 2, null, toolContext);

        assertThat(result.items()).extracting(TalentSummary::maskedName).containsExactly("구**");
        assertThat(cards)
                .extracting(TalentCard::resumeId, TalentCard::name, TalentCard::email,
                        TalentCard::applied, TalentCard::recommendationReason)
                .containsExactly(tuple(7L, "구민수", "koo@test.com", null, "8년차 백엔드 개발자"));
    }

    @Test
    @DisplayName("직무를 기술로 넣어 결과가 없으면 제목 키워드로 다시 찾는다")
    void search_skillAsKeywordFallback() {
        Resume resume = resume(7L, "구민수", "koo@test.com", "8년차 백엔드 개발자");
        when(resumeSearchRepository.searchPublicResumes(isNull(), eq("백엔드"), eq(5), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(resumeSearchRepository.searchPublicResumes(eq("백엔드"), isNull(), eq(5), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(resume)));

        assertThat(tools.searchTalents("백엔드", 5, null, toolContext).items()).hasSize(1);
        assertThat(cards).hasSize(1);
    }

    @Test
    @DisplayName("결과가 없으면 카드를 담지 않는다")
    void search_empty() {
        when(resumeSearchRepository.searchPublicResumes(any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        assertThat(tools.searchTalents("Cobol", null, null, toolContext).message()).isNotNull();
        assertThat(cards).isEmpty();
    }
}
