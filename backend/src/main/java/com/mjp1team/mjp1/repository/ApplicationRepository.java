package com.mjp1team.mjp1.repository;

import com.mjp1team.mjp1.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // 중복 지원 방지
    boolean existsByApplicantIdAndJobPostingId(Long memberId, Long jobPostingId);

    // 내 지원 목록 (최근 지원 순), 공고 정보도 같이
    @Query("""
            SELECT a FROM Application a
            JOIN FETCH a.jobPosting
            WHERE a.applicant.id = :memberId
            ORDER BY a.createdAt DESC
            """)
    List<Application> findMyApplications(@Param("memberId") Long memberId);

    // 공고별 지원자 수 (공고 화면·챗봇 경쟁 현황용)
    long countByJobPostingId(Long jobPostingId);
}
