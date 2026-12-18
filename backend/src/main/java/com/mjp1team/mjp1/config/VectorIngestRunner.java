package com.mjp1team.mjp1.config;

import com.mjp1team.mjp1.ai.rag.JobDocumentService;
import com.mjp1team.mjp1.ai.rag.ResumeDocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(4)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "rag.ingest-on-startup", havingValue = "true", matchIfMissing = true)
public class VectorIngestRunner implements ApplicationRunner {

    private final JobDocumentService jobDocumentService;
    private final ResumeDocumentService resumeDocumentService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            int chunks = jobDocumentService.ingestJobPostings();
            log.info("채용공고 벡터 적재 완료: {}개 청크", chunks);
        } catch (Exception e) {
            log.warn("채용공고 벡터 적재 실패 - 공고 검색 결과가 비어 있을 수 있습니다", e);
        }

        try {
            int chunks = resumeDocumentService.ingestResumes();
            log.info("공개 이력서 벡터 적재 완료: {}개 청크", chunks);
        } catch (Exception e) {
            log.warn("공개 이력서 벡터 적재 실패 - 인재 추천 결과가 비어 있을 수 있습니다", e);
        }
    }
}
