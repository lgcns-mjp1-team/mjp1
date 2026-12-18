package com.mjp1team.mjp1.repository;

import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // 이미 지원한 공고인지 확인 (중복 지원 방지)
    boolean existsByResumeIdAndJobPostingId(Long resumeId, Long jobPostingId);

    // 이 이력서로 지원한 내역이 있는지 (지원 내역이 있으면 이력서 삭제를 막는다)
    boolean existsByResumeId(Long resumeId);

    // 내 지원 목록 (최근 지원 순). 공고 정보도 같이 가져온다(join fetch → 공고마다 쿼리가 따로 나가지 않음)
    @Query("""
            SELECT a FROM Application a
            JOIN FETCH a.jobPosting
            WHERE a.resume.member.id = :memberId
            ORDER BY a.createdAt DESC
            """)
    List<Application> findMyApplications(@Param("memberId") Long memberId);

    // 공고별 지원자 수 (공고 화면·챗봇 경쟁 현황용)
    long countByJobPostingId(Long jobPostingId);

    // 지원자 수 조회 결과 한 줄 (공고 id, 지원자 수)
    interface ApplicantCount {
        Long getJobPostingId();
        Long getApplicantCount();
    }

    // 여러 공고의 지원자 수를 쿼리 한 번에 센다 (내 공고 목록용)
    @Query("SELECT a.jobPosting.id AS jobPostingId, COUNT(a) AS applicantCount "
            + "FROM Application a WHERE a.jobPosting.id IN :ids GROUP BY a.jobPosting.id")
    List<ApplicantCount> countApplicantsByJobPostingIds(@Param("ids") List<Long> ids);

    // 공고별 지원자 + 이력서 (챗봇 경쟁 분석용 익명 통계)
    @Query("SELECT a FROM Application a JOIN FETCH a.resume WHERE a.jobPosting.id = :postingId")
    List<Application> findApplicantsWithResume(@Param("postingId") Long postingId);

    // 채용담당자가 지원서 목록 확인하는 쿼리
    @Query(value = "select a from Application a join fetch a.resume r join fetch r.member "
            + "where a.jobPosting.id = :postingId",
            countQuery = "select count(a) from Application a where a.jobPosting.id = :postingId")
    Page<Application> findApplicants(@Param("postingId") Long postingId, Pageable pageable);

    // 내 모든 공고에 들어온 지원 (전체 지원자 화면용, 최신순)
    @Query(value = "select a from Application a join fetch a.resume r join fetch r.member "
            + "join fetch a.jobPosting p where p.recruiter.id = :recruiterId "
            + "order by a.createdAt desc",
            countQuery = "select count(a) from Application a where a.jobPosting.recruiter.id = :recruiterId")
    Page<Application> findReceived(@Param("recruiterId") Long recruiterId, Pageable pageable);

    // 같은 조회 + 상태 필터 (지원완료 / 서류합격 / 불합격)
    @Query(value = "select a from Application a join fetch a.resume r join fetch r.member "
            + "join fetch a.jobPosting p where p.recruiter.id = :recruiterId and a.status = :status "
            + "order by a.createdAt desc",
            countQuery = "select count(a) from Application a "
                    + "where a.jobPosting.recruiter.id = :recruiterId and a.status = :status")
    Page<Application> findReceivedByStatus(@Param("recruiterId") Long recruiterId,
            @Param("status") ApplicationStatus status, Pageable pageable);
}
