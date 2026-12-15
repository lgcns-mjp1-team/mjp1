package com.mjp1team.mjp1.resume.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 구직자 이력서 (회원 1명당 1개) - 사람인 이력서 항목 기준
 * - 회원 1명당 1개: user_id 컬럼에 unique 를 걸어 DB에서도 중복을 막는다
 * - 회원(User) 엔티티를 직접 참조하지 않고 회원 번호(userId)만 저장한다
 *   → 회원 기능 코드와 서로 묶이지 않아 따로 개발·테스트할 수 있다
 * - 학력·경력·자격증·활동은 여러 줄이라 @ElementCollection 으로 별도 테이블에 저장한다
 *   (엔티티를 늘리지 않고, 이력서를 지우면 같이 지워진다)
 * - 이름·이메일·연락처 같은 기본 정보는 회원(User) 정보를 그대로 쓴다
 */
@Entity
@Table(name = "resumes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "resume_id")
    private Long id;

    // 작성자 회원 번호. unique = true 로 회원 한 명당 이력서 하나만 저장되게 한다
    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    // ===== 기본 =====
    @Column(nullable = false, length = 100)
    private String title;           // 이력서 제목

    @Enumerated(EnumType.STRING)
    @Column(name = "career_type", nullable = false, length = 20)
    private CareerType careerType;  // 신입 / 경력

    // ===== 희망 근무 조건 =====
    @Column(name = "desired_job", nullable = false, length = 50)
    private String desiredJob;      // 희망 직무

    @Column(name = "desired_location", length = 50)
    private String desiredLocation; // 희망 근무지역

    @Column(name = "employment_type", length = 20)
    private String employmentType;  // 정규직 / 계약직 / 인턴

    @Column(name = "desired_salary", length = 30)
    private String desiredSalary;   // "회사 내규에 따름" 또는 "3,500만원"

    // ===== 스킬·포트폴리오 =====
    // 기술 스택은 "Java, Spring Boot, MariaDB" 처럼 쉼표로 구분해 저장한다
    @Column(nullable = false, length = 500)
    private String skills;

    @Column(name = "portfolio_url", length = 300)
    private String portfolioUrl;    // GitHub, 블로그, 노션 등

    // ===== 여러 줄 항목 =====
    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "resume_educations", joinColumns = @JoinColumn(name = "resume_id"))
    @OrderColumn(name = "sort_order")
    private List<Education> educations = new ArrayList<>();

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "resume_careers", joinColumns = @JoinColumn(name = "resume_id"))
    @OrderColumn(name = "sort_order")
    private List<Career> careers = new ArrayList<>();

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "resume_certificates", joinColumns = @JoinColumn(name = "resume_id"))
    @OrderColumn(name = "sort_order")
    private List<Certificate> certificates = new ArrayList<>();

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "resume_activities", joinColumns = @JoinColumn(name = "resume_id"))
    @OrderColumn(name = "sort_order")
    private List<Activity> activities = new ArrayList<>();

    // ===== 자기소개서 =====
    @Column(name = "cover_letter", nullable = false, columnDefinition = "TEXT")
    private String coverLetter;     // 성장과정·지원동기·강점 등을 자유롭게

    // 채용담당자(AI 인재 추천)에게 공개할지 여부
    @Column(name = "is_public", nullable = false)
    private boolean isPublic;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 수정: 단일 값은 바꾸고, 목록은 비운 뒤 새로 채운다 (변경 감지로 UPDATE/INSERT 실행)
    public void update(Resume source) {
        this.title = source.title;
        this.careerType = source.careerType;
        this.desiredJob = source.desiredJob;
        this.desiredLocation = source.desiredLocation;
        this.employmentType = source.employmentType;
        this.desiredSalary = source.desiredSalary;
        this.skills = source.skills;
        this.portfolioUrl = source.portfolioUrl;
        this.coverLetter = source.coverLetter;
        this.isPublic = source.isPublic;
        replace(this.educations, source.educations);
        replace(this.careers, source.careers);
        replace(this.certificates, source.certificates);
        replace(this.activities, source.activities);
    }

    // 본인 이력서인지 확인 (소유자 검증)
    public boolean isOwnedBy(Long userId) {
        return this.userId.equals(userId);
    }

    private static <T> void replace(List<T> target, List<T> values) {
        target.clear();
        target.addAll(values);
    }
}
