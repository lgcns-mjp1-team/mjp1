package com.mjp1team.mjp1.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 공고 지원 (구직자 1명이 공고 1개에 한 번만 지원)
 * - 구직자(Member) N:1, 채용공고(JobPosting) N:1
 * - (member_id, job_posting_id) 에 unique 를 걸어 DB에서도 중복 지원을 막는다
 * - 지원할 때의 이력서를 JSON 글자로 복사해 둔다(스냅샷)
 *   → 지원한 뒤에 이력서를 고치거나 지워도, 지원 당시 내용이 그대로 남는다
 */
@Entity
@Table(name = "applications",
        uniqueConstraints = @UniqueConstraint(name = "uk_application_member_posting",
                columnNames = {"member_id", "job_posting_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Application extends BaseTimeEntity {   // createdAt = 지원일

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    private Long id;

    // 지원한 구직자
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member applicant;

    // 지원한 공고
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_posting_id", nullable = false)
    private JobPosting jobPosting;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    // 지원 당시 이력서 제목
    @Column(name = "resume_title", nullable = false, length = 100)
    private String resumeTitle;

    // 지원 당시 이력서 전체
    @Column(name = "resume_snapshot", nullable = false, columnDefinition = "TEXT")
    private String resumeSnapshot;

    @Builder
    private Application(Member applicant, JobPosting jobPosting, String resumeTitle, String resumeSnapshot) {
        this.applicant = applicant;
        this.jobPosting = jobPosting;
        this.resumeTitle = resumeTitle;
        this.resumeSnapshot = resumeSnapshot;
        this.status = ApplicationStatus.APPLIED;   // 처음 지원하면 항상 "지원완료"
    }

    // 본인 지원인지 확인
    public boolean isOwnedBy(Long memberId) {
        return applicant.getId().equals(memberId);
    }

    // 아직 결과가 나오지 않은 지원만 취소 가능
    public boolean isCancelable() {
        return status == ApplicationStatus.APPLIED;
    }

    // 채용담당자가 결과를 바꿀 때 사용 (서류합격 / 불합격)
    public void changeStatus(ApplicationStatus status) {
        this.status = status;
    }
}
