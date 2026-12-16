package com.mjp1team.mjp1.repository;

import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.PostingStatus;
import com.mjp1team.mjp1.entity.Role;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class JobPostingRepositoryTest {

    @Autowired
    JobPostingRepository jobPostingRepository;

    @Autowired
    MemberRepository memberRepository;

    Member recruiter;

    @Autowired
    EntityManager em;

    // 각 테스트 전에 작성자(채용담당자)를 먼저 저장한다 (member_id 가 NOT NULL 이므로)
    @BeforeEach
    void setUp() {
        recruiter = memberRepository.save(Member.builder()
                .email("recruiter-test@example.com")
                .password("test-password")
                .name("테스트 채용담당자")
                .role(Role.RECRUITER)
                .build());
    }

    //테스트용 공고를 만드는 메서드
    private JobPosting createJobPosting(LocalDate deadline) {
        return JobPosting.builder()
                .recruiter(recruiter)
                .companyName("가나다소프트")
                .title("Spring Boot 백엔드 개발자")
                .jobCategory("백엔드")
                .requiredSkills("Java, Spring Boot, JPA")
                .minCareerYears(0)
                .location("서울")
                .description("REST API 개발을 함께할 개발자를 찾습니다.")
                .deadline(deadline)
                .build();
    }

    @Test
    @DisplayName("공고를 저장하면 id 가 생성되고 상태는 OPEN 이다")
    void save() {
        //Given
        JobPosting jobPosting = createJobPosting(LocalDate.now().plusDays(30));

        //When
        JobPosting saved = jobPostingRepository.save(jobPosting);

        //Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(PostingStatus.OPEN);   //@Builder.Default 확인
        assertThat(saved.isOwner(recruiter.getId())).isTrue();
        assertThat(saved.getCreatedAt()).isNotNull();
    }



    @Test
    @DisplayName("setter 로 값을 바꾸면 변경 감지로 UPDATE 된다")
    void update() {
        //Given
        JobPosting saved = jobPostingRepository.save(createJobPosting(LocalDate.now().plusDays(30)));
        em.flush();
        em.clear();

        //When
        JobPosting found = jobPostingRepository.findById(saved.getId()).orElseThrow();
        found.update("가나다소프트", "Spring Boot 백엔드 개발자 (경력 1년 이상)", "백엔드",
                "Java, Spring Boot, JPA", 1, "서울", "REST API 개발", LocalDate.now().plusDays(40));
        em.flush();    //save() 를 호출하지 않아도 변경된 값이 UPDATE 된다
        em.clear();

        //Then
        JobPosting updated = jobPostingRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo("Spring Boot 백엔드 개발자 (경력 1년 이상)");
        assertThat(updated.getMinCareerYears()).isEqualTo(1);
    }

    @Test
    @DisplayName("isOpen - 모집 중이고 마감일이 지나지 않았을 때만 true")
    void isOpen() {
        //오늘 마감 → 아직 지원 가능
        assertThat(createJobPosting(LocalDate.now()).isOpen()).isTrue();

        //어제 마감 → 지원 불가
        assertThat(createJobPosting(LocalDate.now().minusDays(1)).isOpen()).isFalse();

    }

    @Test
    @DisplayName("close() 하면 상태가 CLOSED 가 되고 지원할 수 없다")
    void close() {
        JobPosting saved = jobPostingRepository.save(createJobPosting(LocalDate.now().plusDays(30)));

        saved.close();

        assertThat(saved.getStatus()).isEqualTo(PostingStatus.CLOSED);
        assertThat(saved.isOpen()).isFalse();
    }

    @Test
    @DisplayName("isOwner - 작성자가 아니면 false")
    void isOwner() {
        JobPosting saved = jobPostingRepository.save(createJobPosting(LocalDate.now().plusDays(30)));

        assertThat(saved.isOwner(recruiter.getId())).isTrue();
        assertThat(saved.isOwner(recruiter.getId() + 999)).isFalse();   // 다른 회원
    }
}