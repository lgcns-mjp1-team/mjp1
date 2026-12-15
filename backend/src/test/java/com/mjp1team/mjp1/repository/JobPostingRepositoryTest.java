package com.mjp1team.mjp1.repository;

import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.PostingStatus;
import jakarta.persistence.EntityManager;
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
    EntityManager em;

    //테스트용 공고를 만드는 메서드
    private JobPosting createJobPosting(LocalDate deadline) {
        return JobPosting.builder()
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
    }

    @Test
    @DisplayName("저장한 공고를 id 로 다시 조회할 수 있다")
    void findById() {
        //Given
        JobPosting saved = jobPostingRepository.save(createJobPosting(LocalDate.now().plusDays(30)));
        //1차 캐시를 비워서 실제 DB 에서 SELECT 하도록 만든다
        em.flush();
        em.clear();

        //When
        JobPosting found = jobPostingRepository.findById(saved.getId()).orElseThrow();

        //Then
        assertThat(found.getTitle()).isEqualTo("Spring Boot 백엔드 개발자");
        assertThat(found.getMinCareerYears()).isEqualTo(0);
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
        found.setTitle("Spring Boot 백엔드 개발자 (경력 1년 이상)");
        found.setMinCareerYears(1);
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

        //마감 처리한 공고 → 지원 불가
        JobPosting closed = createJobPosting(LocalDate.now().plusDays(10));
        closed.setStatus(PostingStatus.CLOSED);
        assertThat(closed.isOpen()).isFalse();
    }
}