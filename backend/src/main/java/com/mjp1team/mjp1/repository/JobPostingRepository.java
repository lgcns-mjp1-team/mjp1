package com.mjp1team.mjp1.repository;

import com.mjp1team.mjp1.entity.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {

    // 내가 올린 공고 목록 (작성자 = recruiter 의 id 로 찾기, 페이징)
    Page<JobPosting> findByRecruiterId(Long recruiterId, Pageable pageable);

    // 샘플 데이터 중복 방지용: 같은 담당자가 같은 제목의 공고를 이미 올렸는지
    boolean existsByRecruiterIdAndTitle(Long recruiterId, String title);

    Optional<JobPosting> findByCompanyNameAndTitle(String companyName, String title);
}