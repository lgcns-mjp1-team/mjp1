package com.mjp1team.mjp1.config;

import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.MemberRepository;
import com.mjp1team.mjp1.dto.resume.ResumeDTO;
import com.mjp1team.mjp1.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;

/**
 * 초기 데이터: 서버가 켜질 때 샘플 구직자 100명 + 이력서 100개를 넣는다 (DB 설계서 "8. 초기 데이터")
 * - 샘플 회원·이력서가 이미 있으면 건너뛴다 → 서버를 여러 번 켜도 중복으로 안 들어감
 * - 파일: src/main/resources/seed/resumes.json (가상 인물)
 * - 회원: seeker01@test.com ~ seeker100@test.com, 역할 SEEKER, 비밀번호는 아래 SEED_PASSWORD (테스트용)
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Order(2)
public class ResumeSeedRunner implements ApplicationRunner {

    // 로컬 테스트용 공통 비밀번호 (실제 서비스용 아님)
    private static final String SEED_PASSWORD = "test1234!";

    private final ResumeRepository resumeRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        ClassPathResource file = new ClassPathResource("seed/resumes.json");
        if (!file.exists()) {
            log.info("seed/resumes.json 이 없어서 샘플 이력서를 넣지 않습니다");
            return;
        }
        JsonMapper mapper = JsonMapper.builder().build();
        try (InputStream in = file.getInputStream()) {
            JsonNode items = mapper.readTree(in).get("items");
            int added = 0;
            for (JsonNode item : items) {
                Member member = findOrCreateSeeker(item.get("user"));
                if (resumeRepository.existsByMemberId(member.getId())) {
                    continue;
                }
                ResumeDTO.Request request = mapper.treeToValue(item.get("resume"), ResumeDTO.Request.class);
                resumeRepository.save(request.toEntity(member));
                added++;
            }
            if (added > 0) {
                log.info("샘플 구직자·이력서 {}개를 넣었습니다", added);
            }
        }
    }

    // 같은 이메일 회원이 이미 있으면 그대로 쓰고, 없으면 구직자로 새로 만든다
    private Member findOrCreateSeeker(JsonNode user) {
        String email = user.get("email").asString();
        return memberRepository.findByEmail(email)
                .orElseGet(() -> memberRepository.save(Member.builder()
                        .email(email)
                        .password(passwordEncoder.encode(SEED_PASSWORD))
                        .name(user.get("name").asString())
                        .role(Role.SEEKER)
                        .build()));
    }
}
