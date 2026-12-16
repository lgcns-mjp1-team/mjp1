
package com.mjp1team.mjp1.ai.rag;

import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

import java.util.List;
import java.util.Map;

@Service
public class JobDocumentService {

    private final VectorStore vectorStore;
    private final JobPostingRepository jobPostingRepository;

    public JobDocumentService(
            VectorStore vectorStore,
            JobPostingRepository jobPostingRepository
    ) {
        this.vectorStore = vectorStore;
        this.jobPostingRepository = jobPostingRepository;
    }

    // 기존 테스트용 TXT 문서 적재
    public int ingest(Resource resource) {

        TextReader reader = new TextReader(resource);

        reader.getCustomMetadata().put(
                "collection", "jobs_test");
        reader.getCustomMetadata().put(
                "filename", resource.getFilename());

        List<Document> documents = reader.get();

        return storeDocuments(documents);
    }

    // 실제 DB 채용공고 적재
    public int ingestJobPostings() {

        List<Document> documents = jobPostingRepository
                .findAll()
                .stream()
                .filter(JobPosting::isOpen)
                .map(this::toDocument)
                .toList();

        // 기존 채용공고 벡터 데이터 삭제
        FilterExpressionBuilder b = new FilterExpressionBuilder();

        vectorStore.delete(
                b.eq("collection", "jobs").build()
        );

        // 최신 채용공고 데이터 재적재
        return storeDocuments(documents);
    }

    // JobPosting Entity → Spring AI Document
    private Document toDocument(JobPosting posting) {

        String content = """
                회사명: %s
                채용 직무: %s
                직무 카테고리: %s
                요구 기술: %s
                최소 경력: %d년
                근무 지역: %s
                상세 설명: %s
                마감일: %s
                """.formatted(
                posting.getCompanyName(),
                posting.getTitle(),
                posting.getJobCategory(),
                posting.getRequiredSkills(),
                posting.getMinCareerYears(),
                posting.getLocation(),
                posting.getDescription(),
                posting.getDeadline()
        );

        Map<String, Object> metadata = Map.of(
                "collection", "jobs",
                "jobPostingId", posting.getId().toString(),
                "companyName", posting.getCompanyName(),
                "jobCategory", posting.getJobCategory(),
                "location", posting.getLocation(),
                "minCareerYears", posting.getMinCareerYears(),
                "deadline", posting.getDeadline().toString(),
                "status", posting.getStatus().name()
        );

        return new Document(content, metadata);
    }

    // 공통 문서 분할 및 저장
    private int storeDocuments(List<Document> documents) {

        if (documents.isEmpty()) {
            return 0;
        }

        TokenTextSplitter splitter =
                TokenTextSplitter.builder().build();

        List<Document> chunks = splitter.apply(documents);

        vectorStore.add(chunks);

        return chunks.size();
    }
}
