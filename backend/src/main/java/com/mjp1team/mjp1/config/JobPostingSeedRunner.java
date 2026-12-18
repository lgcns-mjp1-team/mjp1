package com.mjp1team.mjp1.config;

import com.mjp1team.mjp1.dto.posting.JobPostingDTO;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import com.mjp1team.mjp1.repository.MemberRepository;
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
import java.util.Optional;

/**
 * 초기 데이터: 서버가 켜질 때 샘플 채용담당자 8명 + 채용공고 40개를 넣는다
 * - 같은 담당자·같은 제목의 공고가 이미 있으면 건너뛴다 → 서버를 여러 번 켜도 중복으로 안 들어감
 * - 파일: src/main/resources/seed/job-postings.json (가상 회사·가상 데이터)
 * - 회원: recruiter01@test.com ~ recruiter08@test.com, 역할 RECRUITER, 비밀번호는 아래 SEED_PASSWORD (테스트용)
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Order(1)
public class JobPostingSeedRunner implements ApplicationRunner {

    // 로컬 테스트용 공통 비밀번호 (실제 서비스용 아님)
    private static final String SEED_PASSWORD = "test1234!";

    private final JobPostingRepository jobPostingRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        ClassPathResource file = new ClassPathResource("seed/job-postings.json");
        if (!file.exists()) {
            log.info("seed/job-postings.json 이 없어서 샘플 채용공고를 넣지 않습니다");
            return;
        }
        JsonMapper mapper = JsonMapper.builder().build();
        try (InputStream in = file.getInputStream()) {
            JsonNode items = mapper.readTree(in).get("items");
            int added = 0;
            int updated = 0;
            for (JsonNode item : items) {
                Member recruiter = findOrCreateRecruiter(item.get("recruiter"));
                JobPostingDTO.Request request = mapper.treeToValue(item.get("posting"), JobPostingDTO.Request.class);

                // 이미 넣은 공고면 새로 넣지 않고, 지역만 seed 파일과 맞춘다 (지역 선택지 변경 반영)
                Optional<JobPosting> existing =
                        jobPostingRepository.findByRecruiterIdAndTitle(recruiter.getId(), request.title());
                if (existing.isPresent()) {
                    JobPosting saved = existing.get();
                    if (!saved.getLocation().equals(request.location())) {
                        saved.changeLocation(request.location());   // @Transactional 안이라 변경 감지로 UPDATE
                        updated++;
                    }
                    continue;
                }

                JobPosting jobPosting = JobPosting.builder()
                        .recruiter(recruiter)
                        .companyName(request.companyName())
                        .title(request.title())
                        .jobCategory(request.jobCategory())
                        .requiredSkills(request.requiredSkills())
                        .minCareerYears(request.minCareerYears())
                        .location(request.location())
                        .description(request.description())
                        .deadline(request.deadline())
                        .build();

                // 샘플 중 일부는 마감 상태로 넣는다 (목록 화면 확인용)
                if (item.has("closed") && item.get("closed").booleanValue()) {
                    jobPosting.close();
                }

                jobPostingRepository.save(jobPosting);
                added++;
            }
            if (added > 0) {
                log.info("샘플 채용담당자·채용공고 {}개를 넣었습니다", added);
            }
            if (updated > 0) {
                log.info("샘플 채용공고 {}개의 근무 지역을 공통 선택지에 맞게 고쳤습니다", updated);
            }
        }
    }

    // 같은 이메일 회원이 이미 있으면 그대로 쓰고, 없으면 채용담당자로 새로 만든다
    private Member findOrCreateRecruiter(JsonNode user) {
        String email = user.get("email").asString();
        return memberRepository.findByEmail(email)
                .orElseGet(() -> memberRepository.save(Member.builder()
                        .email(email)
                        .password(passwordEncoder.encode(SEED_PASSWORD))
                        .name(user.get("name").asString())
                        .role(Role.RECRUITER)
                        .build()));
    }
}