package com.mjp1team.mjp1.repository;

import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.PostingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {

    // 내가 올린 공고 목록 (작성자 = recruiter 의 id 로 찾기, 페이징)
    Page<JobPosting> findByRecruiterId(Long recruiterId, Pageable pageable);

    // 내 공고 중 모집 중: OPEN 이고 마감일이 오늘 이후 (페이징)
    Page<JobPosting> findByRecruiterIdAndStatusAndDeadlineGreaterThanEqual(
            Long recruiterId, PostingStatus status, LocalDate deadline, Pageable pageable);

    // 내 공고 중 마감: 직접 마감했거나(CLOSED) 마감일이 지난 공고 (페이징)
    @Query("SELECT j FROM JobPosting j WHERE j.recruiter.id = :recruiterId AND (j.status = :closed OR j.deadline < :today)")
    Page<JobPosting> findClosedByRecruiterId(
            @Param("recruiterId") Long recruiterId,
            @Param("closed") PostingStatus closed,
            @Param("today") LocalDate today,
            Pageable pageable);

    // 샘플 데이터 중복 방지용: 같은 담당자가 같은 제목의 공고를 이미 올렸는지
    boolean existsByRecruiterIdAndTitle(Long recruiterId, String title);

    Optional<JobPosting> findByCompanyNameAndTitle(String companyName, String title);

    // 샘플 데이터 정리용: 같은 담당자가 올린 같은 제목의 공고 찾기
    Optional<JobPosting> findByRecruiterIdAndTitle(Long recruiterId, String title);
}