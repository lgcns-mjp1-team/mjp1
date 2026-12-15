package com.mjp1team.mjp1.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_postings")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
//TODO: BaseTimeEntity 가 올라오면 extends BaseTimeEntity 추가
public class JobPosting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_posting_id")
    private Long id;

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
    @Builder.Default
    private PostingStatus status = PostingStatus.OPEN;

    //지금 지원 가능한 공고인지 (모집 중이고, 마감일이 지나지 않았는지)
    public boolean isOpen() {
        return status == PostingStatus.OPEN && !deadline.isBefore(LocalDate.now());
    }
}