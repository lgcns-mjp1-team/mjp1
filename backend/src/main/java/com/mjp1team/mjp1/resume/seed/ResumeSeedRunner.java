package com.mjp1team.mjp1.resume.seed;

import com.mjp1team.mjp1.resume.dto.ResumeDTO;
import com.mjp1team.mjp1.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;

/**
 * 초기 데이터: 서버가 켜질 때 샘플 이력서 30개를 넣는다 (DB 설계서 "8. 초기 데이터")
 * - 이력서가 하나도 없을 때만 넣는다 → 서버를 여러 번 켜도 중복으로 안 들어감
 * - 파일: src/main/resources/seed/resumes.json (가상 인물)
 * TODO(임시): 회원 기능이 나오기 전이라 회원 번호를 1001~1030 으로 넣는다.
 *       회원 기능이 나오면 seeker01@test.com 같은 회원을 먼저 만들고 그 번호로 바꾼다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResumeSeedRunner implements ApplicationRunner {

    private static final long TEMP_USER_ID_START = 1001L;

    private final ResumeRepository resumeRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        if (resumeRepository.count() > 0) {
            return;
        }
        ClassPathResource file = new ClassPathResource("seed/resumes.json");
        if (!file.exists()) {
            log.info("seed/resumes.json 이 없어서 샘플 이력서를 넣지 않습니다");
            return;
        }
        JsonMapper mapper = JsonMapper.builder().build();
        try (InputStream in = file.getInputStream()) {
            JsonNode items = mapper.readTree(in).get("items");
            long userId = TEMP_USER_ID_START;
            for (JsonNode item : items) {
                ResumeDTO.Request request = mapper.treeToValue(item.get("resume"), ResumeDTO.Request.class);
                resumeRepository.save(request.toEntity(userId++));
            }
            log.info("샘플 이력서 {}개를 넣었습니다", items.size());
        }
    }
}
