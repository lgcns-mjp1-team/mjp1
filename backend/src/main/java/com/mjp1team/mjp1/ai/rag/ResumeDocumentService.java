package com.mjp1team.mjp1.ai.rag;

import com.mjp1team.mjp1.entity.Career;
import com.mjp1team.mjp1.entity.Certificate;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.repository.ResumeRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// 공개 이력서를 벡터로 적재 (실명·연락처·자기소개서는 넣지 않는다)
@Service
public class ResumeDocumentService {

    static final String COLLECTION = "resumes";

    private final VectorStore vectorStore;
    private final ResumeRepository resumeRepository;

    public ResumeDocumentService(VectorStore vectorStore, ResumeRepository resumeRepository) {
        this.vectorStore = vectorStore;
        this.resumeRepository = resumeRepository;
    }

    @Transactional(readOnly = true)
    public int ingestResumes() {

        List<Document> documents = resumeRepository.findAllPublic()
                .stream()
                .map(ResumeDocumentService::toDocument)
                .toList();

        vectorStore.delete(new FilterExpressionBuilder().eq("collection", COLLECTION).build());

        if (documents.isEmpty()) {
            return 0;
        }

        List<Document> chunks = TokenTextSplitter.builder().build().apply(documents);
        vectorStore.add(chunks);
        return chunks.size();
    }

    static Document toDocument(Resume resume) {

        String content = """
                이력서 제목: %s
                희망 직무: %s
                보유 기술: %s
                총 경력: %d년
                자격증: %s
                경력 사항: %s
                """.formatted(
                orEmpty(resume.getTitle()),
                orEmpty(resume.getDesiredJob()),
                orEmpty(resume.getSkills()),
                resume.getCareerYears() == null ? 0 : resume.getCareerYears(),
                resume.getCertificates().stream()
                        .map(Certificate::getName)
                        .collect(Collectors.joining(", ")),
                resume.getCareers().stream()
                        .map(ResumeDocumentService::careerLine)
                        .collect(Collectors.joining(" / "))
        );

        Map<String, Object> metadata = Map.of(
                "collection", COLLECTION,
                "resumeId", resume.getId().toString(),
                "desiredJob", orEmpty(resume.getDesiredJob()),
                "desiredLocation", orEmpty(resume.getDesiredLocation()),
                "careerYears", resume.getCareerYears() == null ? 0 : resume.getCareerYears()
        );

        return new Document(content, metadata);
    }

    private static String careerLine(Career career) {
        return "%s %s %s".formatted(
                orEmpty(career.getCompanyName()),
                orEmpty(career.getPosition()),
                orEmpty(career.getDuties())).trim();
    }

    private static String orEmpty(String value) {
        return value == null ? "" : value;
    }
}
