package com.mjp1team.mjp1.ai.rag.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobDocumentService {

    private final VectorStore vectorStore;

    public JobDocumentService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int ingest(Resource resource) {

        // 1. 채용공고 TXT 파일 읽기
        TextReader reader = new TextReader(resource);

        // 2. 메타데이터 설정
        reader.getCustomMetadata().put("collection", "jobs_test");
        reader.getCustomMetadata().put("filename", resource.getFilename());

        List<Document> documents = reader.get();

        // 3. 문서 분할
        TokenTextSplitter splitter =
                TokenTextSplitter.builder().build();

        List<Document> chunks = splitter.apply(documents);

        // 4. 임베딩 및 PGvector 저장
        vectorStore.add(chunks);

        // 5. 저장한 문서 조각 개수 반환
        return chunks.size();
    }
}
