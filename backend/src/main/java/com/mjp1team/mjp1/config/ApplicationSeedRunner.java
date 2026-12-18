package com.mjp1team.mjp1.config;

import com.mjp1team.mjp1.entity.ApplicationStatus;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.exception.BusinessException;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import com.mjp1team.mjp1.repository.MemberRepository;
import com.mjp1team.mjp1.repository.ResumeRepository;
import com.mjp1team.mjp1.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;


@Slf4j
@Component
@Order(3)
@RequiredArgsConstructor
public class ApplicationSeedRunner implements ApplicationRunner {

    private final MemberRepository memberRepository;
    private final ResumeRepository resumeRepository;
    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationService applicationService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        ClassPathResource file = new ClassPathResource("seed/applications.json");
        if (!file.exists()) {
            log.info("seed/applications.json 이 없어서 샘플 지원을 넣지 않습니다");
            return;
        }
        JsonMapper mapper = JsonMapper.builder().build();
        try (InputStream in = file.getInputStream()) {
            int added = 0;
            int skipped = 0;
            for (JsonNode item : mapper.readTree(in).get("items")) {
                Member seeker = memberRepository.findByEmail(item.get("seeker").asString()).orElse(null);
                JobPosting posting = jobPostingRepository
                        .findByCompanyNameAndTitle(item.get("companyName").asString(), item.get("title").asString())
                        .orElse(null);
                Resume resume = (seeker == null) ? null : resumeRepository.findByMemberId(seeker.getId()).orElse(null);
                if (resume == null || posting == null) {
                    log.warn("지원 시드를 건너뜁니다(회원·이력서·공고를 못 찾음): {}", item);
                    continue;
                }
                if (applicationRepository.existsByResumeIdAndJobPostingId(resume.getId(), posting.getId())) {
                    continue;   // 이미 넣은 지원
                }

                try {
                    var created = applicationService.apply(seeker.getId(), posting.getId());

                    ApplicationStatus status = ApplicationStatus.valueOf(item.get("status").asString());
                    if (status != ApplicationStatus.APPLIED) {
                        applicationRepository.findById(created.applicationId()).ifPresent(a -> {
                            a.changeStatus(status);
                            applicationRepository.save(a);
                        });
                    }
                    added++;
                } catch (BusinessException e) {
                    // 마감된 공고 등 시드가 맞지 않으면 서버를 죽이지 않고 건너뜀
                    log.warn("지원 시드를 건너뜁니다: {} ({})", posting.getTitle(), e.getMessage());
                    skipped++;
                }
            }
            if (added > 0) {
                log.info("샘플 지원 {}건을 넣었습니다", added);
            }
            if (skipped > 0) {
                log.warn("샘플 지원 {}건을 건너뛰었어요(마감된 공고 등)", skipped);
            }
        }
    }
}