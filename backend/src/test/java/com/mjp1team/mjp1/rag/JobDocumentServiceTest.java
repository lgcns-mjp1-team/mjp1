
package com.mjp1team.mjp1.rag;

import com.mjp1team.mjp1.ai.rag.JobDocumentService;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class JobDocumentServiceTest {

    @Autowired
    private JobDocumentService jobDocumentService;

    @Autowired
    private JobPostingRepository jobPostingRepository;

    // 기존 TXT 문서 적재 테스트
    @Test
    void ingestJobDocuments() {

        String[] files = {
                "rag/jobs/job-001.txt",
                "rag/jobs/job-002.txt",
                "rag/jobs/job-003.txt"
        };

        int totalChunks = 0;

        for (String file : files) {

            int count = jobDocumentService.ingest(
                    new ClassPathResource(file)
            );

            System.out.println(file + " : " + count + " chunks");

            assertTrue(count > 0);

            totalChunks += count;
        }

        System.out.println("전체 적재 Chunk 수: " + totalChunks);
    }

    // 실제 DB 채용공고 적재 테스트
    @Test
    void ingestJobPostings() {

        long totalPostings = jobPostingRepository.count();

        long openPostings = jobPostingRepository.findAll()
                .stream()
                .filter(JobPosting::isOpen)
                .count();

        System.out.println("전체 채용공고 수: " + totalPostings);
        System.out.println("모집 중인 공고 수: " + openPostings);

        assertTrue(openPostings > 0,
                "DB에 모집 중인 채용공고가 없습니다.");

        int totalChunks = jobDocumentService.ingestJobPostings();

        System.out.println("실제 공고 적재 Chunk 수: " + totalChunks);

        assertTrue(totalChunks > 0,
                "채용공고 문서 적재에 실패했습니다.");
    }
}
