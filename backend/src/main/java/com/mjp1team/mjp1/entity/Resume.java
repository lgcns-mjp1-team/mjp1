package com.mjp1team.mjp1.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 구직자 이력서 (회원 1명당 1개) - 사람인 이력서 항목 기준
 * - 회원(Member)과 1:1 관계. member_id 컬럼에 unique 를 걸어 DB에서도 회원당 1개만 저장되게 한다
 *   (인재 검색에서 r.member.name 으로 작성자 이름을 찾을 수 있다)
 * - 학력·경력·자격증·활동은 여러 줄이라 @ElementCollection 으로 별도 테이블에 저장한다
 *   (엔티티를 늘리지 않고, 이력서를 지우면 같이 지워진다)
 * - 이름·이메일 같은 기본 정보는 회원(Member) 정보를 그대로 쓴다
 */
@Entity
@Table(name = "resumes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Resume extends BaseTimeEntity {   // createdAt·updatedAt 은 BaseTimeEntity 가 자동으로 채움

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "resume_id")
    private Long id;

    // 작성자 회원. LAZY = 이력서를 조회할 때 회원 정보는 실제로 쓸 때만 가져온다
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false, unique = true)
    private Member member;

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

    // 총 경력(년). 경력 목록으로 계산해 저장해 둔다 → 인재 검색에서 "경력 N년 이상" 조건에 사용
    @Column(name = "career_years", nullable = false)
    private Integer careerYears;

    // 채용담당자(AI 인재 추천)에게 공개할지 여부
    @Column(name = "is_public", nullable = false)
    private boolean isPublic;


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
        this.careerYears = source.careerYears;
    }

    // 경력 목록으로 총 경력 연수를 계산한다 (개월 수를 모두 더해 12로 나눔, 1년 미만은 0년)
    // 재직 중이면 이번 달까지로 계산한다
    public static int calcCareerYears(List<Career> careers) {
        long months = 0;
        for (Career c : careers) {
            try {
                YearMonth start = YearMonth.parse(c.getStartDate());
                YearMonth end = (c.isCurrentlyEmployed() || c.getEndDate() == null || c.getEndDate().isBlank())
                        ? YearMonth.now() : YearMonth.parse(c.getEndDate());
                months += Math.max(0, start.until(end, ChronoUnit.MONTHS) + 1);
            } catch (Exception e) {
                // 날짜 형식이 이상한 줄은 계산에서 뺀다
            }
        }
        return (int) (months / 12);
    }

    private static <T> void replace(List<T> target, List<T> values) {
        target.clear();
        target.addAll(values);
    }
}
