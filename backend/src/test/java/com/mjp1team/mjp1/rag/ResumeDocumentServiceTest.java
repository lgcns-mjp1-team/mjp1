package com.mjp1team.mjp1.rag;

import com.mjp1team.mjp1.ai.rag.ResumeDocumentService;
import com.mjp1team.mjp1.entity.Career;
import com.mjp1team.mjp1.entity.Certificate;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.repository.ResumeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ResumeDocumentServiceTest {

    private final VectorStore vectorStore = mock(VectorStore.class);
    private final ResumeRepository resumeRepository = mock(ResumeRepository.class);
    private final ResumeDocumentService service = new ResumeDocumentService(vectorStore, resumeRepository);

    @Test
    @DisplayName("공개 이력서를 적재하고 실명·자기소개서는 넣지 않는다")
    void ingest_excludesPersonalInfo() {
        Member member = mock(Member.class);
        when(member.getName()).thenReturn("홍길동");
        Certificate certificate = mock(Certificate.class);
        when(certificate.getName()).thenReturn("정보처리기사");
        Career career = mock(Career.class);
        when(career.getCompanyName()).thenReturn("이전회사");
        when(career.getPosition()).thenReturn("사원");
        when(career.getDuties()).thenReturn("주문 API 개발");

        Resume resume = mock(Resume.class);
        when(resume.getId()).thenReturn(7L);
        when(resume.getMember()).thenReturn(member);
        when(resume.getTitle()).thenReturn("백엔드 개발자 이력서");
        when(resume.getDesiredJob()).thenReturn("백엔드");
        when(resume.getSkills()).thenReturn("Java, Spring");
        when(resume.getCareerYears()).thenReturn(2);
        when(resume.getDesiredLocation()).thenReturn("서울");
        when(resume.getCoverLetter()).thenReturn("비밀 자기소개서");
        when(resume.getCertificates()).thenReturn(List.of(certificate));
        when(resume.getCareers()).thenReturn(List.of(career));
        when(resumeRepository.findAllPublic()).thenReturn(List.of(resume));

        int chunks = service.ingestResumes();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Document>> captor = ArgumentCaptor.forClass(List.class);
        verify(vectorStore).delete(any(Filter.Expression.class));
        verify(vectorStore).add(captor.capture());

        Document doc = captor.getValue().get(0);
        assertThat(chunks).isEqualTo(1);
        assertThat(doc.getText())
                .contains("백엔드 개발자 이력서", "Java, Spring", "정보처리기사", "주문 API 개발", "2년")
                .doesNotContain("홍길동", "비밀 자기소개서");
        assertThat(doc.getMetadata())
                .containsEntry("collection", "resumes")
                .containsEntry("resumeId", "7");
    }

    @Test
    @DisplayName("공개 이력서가 없으면 기존 벡터만 지우고 추가하지 않는다")
    void ingest_empty() {
        when(resumeRepository.findAllPublic()).thenReturn(List.of());

        assertThat(service.ingestResumes()).isZero();
        verify(vectorStore).delete(any(Filter.Expression.class));
        verify(vectorStore, never()).add(any());
    }
}
