package com.mjp1team.mjp1.rag;

import com.mjp1team.mjp1.ai.rag.service.JobDocumentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class JobDocumentServiceTest {

    @Autowired
    private JobDocumentService jobDocumentService;

    @Test
    void ingestJobDocuments() {

        // 1. 테스트용 채용공고 파일 목록
        String[] files = {
                "rag/jobs/job-001.txt",
                "rag/jobs/job-002.txt",
                "rag/jobs/job-003.txt"
        };

        int totalChunks = 0;

        // 2. 각 파일을 순서대로 적재
        for (String file : files) {

            int count = jobDocumentService.ingest(
                    new ClassPathResource(file)
            );

            System.out.println(file + " : " + count + " chunks");

            // 3. 적재 결과 검증
            assertTrue(count > 0);

            totalChunks += count;
        }

        System.out.println("전체 적재 Chunk 수: " + totalChunks);
    }
}
