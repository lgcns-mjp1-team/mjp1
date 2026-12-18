package com.mjp1team.mjp1.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_postings")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class JobPosting extends BaseTimeEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_posting_id")
    private Long id;

    //N:1 JobPosting(N) - Member(1) : 공고를 등록한 채용담당자
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member recruiter;

    @Column(nullable = false, length = 100)
    private String companyName;

    @Column(nullable = false, length = 100)
    private String title;

    //직무 카테고리
    @Column(nullable = false, length = 50)
    private String jobCategory;

    //요구하는 기술 (ex: "Java, Spring Boot, MySQL")
    @Column(nullable = false, length = 500)
    private String requiredSkills;

    //최소 경력 (0 = 신입도 가능함을 뜻함)
    @Column(nullable = false)
    private Integer minCareerYears;

    @Column(nullable = false, length = 50)
    private String location;

    //상세 설명은 길 수 있으므로 TEXT 타입으로 설정
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    //마감일
    @Column(nullable = false)
    private LocalDate deadline;

    //DB에 "OPEN", "CLOSED" 문자열로 저장한다
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    //빌더로 만들어도 기본값 OPEN 이 유지되도록 한다
    private PostingStatus status;

    @Builder
    private JobPosting(Member recruiter, String companyName, String title, String jobCategory,
                       String requiredSkills, Integer minCareerYears, String location,
                       String description, LocalDate deadline) {
        this.recruiter = recruiter;
        this.companyName = companyName;
        this.title = title;
        this.jobCategory = jobCategory;
        this.requiredSkills = requiredSkills;
        this.minCareerYears = minCareerYears;
        this.location = location;
        this.description = description;
        this.deadline = deadline;
        this.status = PostingStatus.OPEN;
    }

    //공고 수정
    public void update(String companyName, String title, String jobCategory, String requiredSkills,
                       Integer minCareerYears, String location, String description, LocalDate deadline) {
        this.companyName = companyName;
        this.title = title;
        this.jobCategory = jobCategory;
        this.requiredSkills = requiredSkills;
        this.minCareerYears = minCareerYears;
        this.location = location;
        this.description = description;
        this.deadline = deadline;
    }

    // 샘플 데이터 정리용: 근무 지역만 바꾼다 (지역 선택지가 바뀌었을 때 seed 와 맞추기)
    public void changeLocation(String location) {
        this.location = location;
    }

    //공고 마감
    public void close() {
        this.status = PostingStatus.CLOSED;
    }

    //공고 등록자인지 검증
    public boolean isOwner(Long memberId) {
        return recruiter.getId().equals(memberId);
    }

    //지금 지원 가능한 공고인지 (모집 중이고, 마감일이 지나지 않았는지)
    public boolean isOpen() {
        return status == PostingStatus.OPEN && !deadline.isBefore(LocalDate.now());
    }
}