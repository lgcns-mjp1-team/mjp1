package com.mjp1team.mjp1.resume.dto;

import com.mjp1team.mjp1.resume.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ResumeDTO {

    // 년월 형식 "2024-02" (비워 두는 것도 허용)
    private static final String YEAR_MONTH = "^$|^\\d{4}-(0[1-9]|1[0-2])$";
    private static final String YEAR_MONTH_MSG = "날짜는 2024-02 형식으로 입력해 주세요";

    // ===== 등록·수정 요청 (같은 항목을 쓰므로 하나로 사용) =====
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotBlank(message = "이력서 제목을 입력해 주세요")
        @Size(max = 100, message = "제목은 100자 이내로 입력해 주세요")
        private String title;

        @NotNull(message = "신입/경력을 선택해 주세요")
        private CareerType careerType;

        @NotBlank(message = "희망 직무를 입력해 주세요")
        @Size(max = 50, message = "희망 직무는 50자 이내로 입력해 주세요")
        private String desiredJob;

        @Size(max = 50) private String desiredLocation;
        @Size(max = 20) private String employmentType;
        @Size(max = 30) private String desiredSalary;

        @NotBlank(message = "기술 스택을 입력해 주세요")
        @Size(max = 500, message = "기술 스택은 500자 이내로 입력해 주세요")
        private String skills;

        @Size(max = 300, message = "포트폴리오 주소는 300자 이내로 입력해 주세요")
        private String portfolioUrl;

        // @Valid: 목록 안의 각 줄도 검사한다
        @Builder.Default
        @Valid @Size(max = 10, message = "학력은 10개까지 입력할 수 있어요")
        private List<EducationItem> educations = new ArrayList<>();

        @Builder.Default
        @Valid @Size(max = 20, message = "경력은 20개까지 입력할 수 있어요")
        private List<CareerItem> careers = new ArrayList<>();

        @Builder.Default
        @Valid @Size(max = 20, message = "자격증·어학은 20개까지 입력할 수 있어요")
        private List<CertificateItem> certificates = new ArrayList<>();

        @Builder.Default
        @Valid @Size(max = 20, message = "활동은 20개까지 입력할 수 있어요")
        private List<ActivityItem> activities = new ArrayList<>();

        @NotBlank(message = "자기소개서를 입력해 주세요")
        @Size(max = 5000, message = "자기소개서는 5000자 이내로 입력해 주세요")
        private String coverLetter;

        // boolean 대신 Boolean: Lombok + Jackson 이 boolean isXxx 를 "xxx" 로 바꿔서 JSON "isPublic" 을 못 받기 때문
        private Boolean isPublic;

        // 요청 → 엔티티 (작성자는 요청 본문이 아니라 로그인 사용자 번호로 넣는다)
        public Resume toEntity(Long userId) {
            return Resume.builder()
                    .userId(userId)
                    .title(title)
                    .careerType(careerType)
                    .desiredJob(desiredJob)
                    .desiredLocation(blankToNull(desiredLocation))
                    .employmentType(blankToNull(employmentType))
                    .desiredSalary(blankToNull(desiredSalary))
                    .skills(skills)
                    .portfolioUrl(blankToNull(portfolioUrl))
                    .educations(map(educations, EducationItem::toEmbeddable))
                    .careers(map(careers, CareerItem::toEmbeddable))
                    .certificates(map(certificates, CertificateItem::toEmbeddable))
                    .activities(map(activities, ActivityItem::toEmbeddable))
                    .coverLetter(coverLetter)
                    .isPublic(Boolean.TRUE.equals(isPublic))
                    .build();
        }
    }

    // ===== 응답 =====
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String title;
        private CareerType careerType;
        private String desiredJob;
        private String desiredLocation;
        private String employmentType;
        private String desiredSalary;
        private String skills;
        private String portfolioUrl;
        private List<EducationItem> educations;
        private List<CareerItem> careers;
        private List<CertificateItem> certificates;
        private List<ActivityItem> activities;
        private String coverLetter;
        private Boolean isPublic;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response fromEntity(Resume r) {
            return Response.builder()
                    .id(r.getId())
                    .title(r.getTitle())
                    .careerType(r.getCareerType())
                    .desiredJob(r.getDesiredJob())
                    .desiredLocation(r.getDesiredLocation())
                    .employmentType(r.getEmploymentType())
                    .desiredSalary(r.getDesiredSalary())
                    .skills(r.getSkills())
                    .portfolioUrl(r.getPortfolioUrl())
                    .educations(map(r.getEducations(), EducationItem::from))
                    .careers(map(r.getCareers(), CareerItem::from))
                    .certificates(map(r.getCertificates(), CertificateItem::from))
                    .activities(map(r.getActivities(), ActivityItem::from))
                    .coverLetter(r.getCoverLetter())
                    .isPublic(r.isPublic())
                    .createdAt(r.getCreatedAt())
                    .updatedAt(r.getUpdatedAt())
                    .build();
        }
    }

    // ===== 여러 줄 항목 (요청·응답 공용) =====

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EducationItem {
        @NotBlank(message = "학교 구분을 선택해 주세요") @Size(max = 20)
        private String schoolType;
        @NotBlank(message = "학교명을 입력해 주세요") @Size(max = 100)
        private String schoolName;
        @Size(max = 100) private String major;
        @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) private String startDate;
        @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) private String endDate;
        @NotBlank(message = "졸업 상태를 선택해 주세요") @Size(max = 20)
        private String graduationStatus;
        @Size(max = 20) private String gpa;

        Education toEmbeddable() {
            return new Education(schoolType, schoolName, blankToNull(major), blankToNull(startDate),
                    blankToNull(endDate), graduationStatus, blankToNull(gpa));
        }

        static EducationItem from(Education e) {
            return new EducationItem(e.getSchoolType(), e.getSchoolName(), e.getMajor(),
                    e.getStartDate(), e.getEndDate(), e.getGraduationStatus(), e.getGpa());
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CareerItem {
        @NotBlank(message = "회사명을 입력해 주세요") @Size(max = 100)
        private String companyName;
        @Size(max = 50) private String department;
        @Size(max = 50) private String position;
        @NotBlank(message = "입사 년월을 입력해 주세요")
        @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) private String startDate;
        @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) private String endDate;
        private Boolean currentlyEmployed;
        @Size(max = 2000, message = "담당 업무는 2000자 이내로 입력해 주세요") private String duties;

        Career toEmbeddable() {
            boolean current = Boolean.TRUE.equals(currentlyEmployed);
            // 재직중이면 퇴사 년월은 저장하지 않는다
            return new Career(companyName, blankToNull(department), blankToNull(position), startDate,
                    current ? null : blankToNull(endDate), current, blankToNull(duties));
        }

        static CareerItem from(Career c) {
            return new CareerItem(c.getCompanyName(), c.getDepartment(), c.getPosition(),
                    c.getStartDate(), c.getEndDate(), c.isCurrentlyEmployed(), c.getDuties());
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CertificateItem {
        @NotBlank(message = "자격증·어학 이름을 입력해 주세요") @Size(max = 100)
        private String name;
        @Size(max = 100) private String issuer;
        @Size(max = 30) private String score;
        @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) private String acquiredDate;

        Certificate toEmbeddable() {
            return new Certificate(name, blankToNull(issuer), blankToNull(score), blankToNull(acquiredDate));
        }

        static CertificateItem from(Certificate c) {
            return new CertificateItem(c.getName(), c.getIssuer(), c.getScore(), c.getAcquiredDate());
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActivityItem {
        @NotBlank(message = "활동 구분을 선택해 주세요") @Size(max = 20)
        private String activityType;
        @NotBlank(message = "활동명을 입력해 주세요") @Size(max = 100)
        private String name;
        @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) private String startDate;
        @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) private String endDate;
        @Size(max = 2000, message = "활동 내용은 2000자 이내로 입력해 주세요") private String description;

        Activity toEmbeddable() {
            return new Activity(activityType, name, blankToNull(startDate), blankToNull(endDate),
                    blankToNull(description));
        }

        static ActivityItem from(Activity a) {
            return new ActivityItem(a.getActivityType(), a.getName(), a.getStartDate(), a.getEndDate(),
                    a.getDescription());
        }
    }

    // ===== 작은 도우미 =====

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static <A, B> List<B> map(List<A> list, java.util.function.Function<A, B> f) {
        if (list == null) return new ArrayList<>();
        return new ArrayList<>(list.stream().map(f).toList());
    }
}
