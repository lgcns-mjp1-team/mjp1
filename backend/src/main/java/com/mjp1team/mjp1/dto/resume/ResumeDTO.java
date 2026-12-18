package com.mjp1team.mjp1.dto.resume;

import com.mjp1team.mjp1.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 이력서 요청·응답 DTO (팀 규칙: DTO 는 record 로 작성)
 * - record: 값만 담는 클래스. 생성자·getter(이름 그대로: title())·equals 가 자동으로 생기고, 만든 뒤 값을 바꿀 수 없다
 */
public class ResumeDTO {

    // 년월 형식 "2024-02" (비워 두는 것도 허용)
    private static final String YEAR_MONTH = "^$|^\\d{4}-(0[1-9]|1[0-2])$";
    private static final String YEAR_MONTH_MSG = "날짜는 2024-02 형식으로 입력해 주세요";

    // ===== 등록·수정 요청 (같은 항목을 쓰므로 하나로 사용) =====
    public record Request(
            @NotBlank(message = "이력서 제목을 입력해 주세요")
            @Size(max = 100, message = "제목은 100자 이내로 입력해 주세요")
            String title,

            @NotNull(message = "신입/경력을 선택해 주세요")
            CareerType careerType,

            @NotBlank(message = "희망 직무를 입력해 주세요")
            @Size(max = 50, message = "희망 직무는 50자 이내로 입력해 주세요")
            String desiredJob,

            @Size(max = 50) String desiredLocation,
            @Size(max = 20) String employmentType,
            @Size(max = 30) String desiredSalary,

            @NotBlank(message = "기술 스택을 입력해 주세요")
            @Size(max = 500, message = "기술 스택은 500자 이내로 입력해 주세요")
            String skills,

            @Size(max = 300, message = "포트폴리오 주소는 300자 이내로 입력해 주세요")
            String portfolioUrl,

            // @Valid: 목록 안의 각 줄도 검사한다
            @Valid @Size(max = 10, message = "학력은 10개까지 입력할 수 있어요")
            List<EducationItem> educations,

            @Valid @Size(max = 20, message = "경력은 20개까지 입력할 수 있어요")
            List<CareerItem> careers,

            @Valid @Size(max = 20, message = "자격증·어학은 20개까지 입력할 수 있어요")
            List<CertificateItem> certificates,

            @Valid @Size(max = 20, message = "활동은 20개까지 입력할 수 있어요")
            List<ActivityItem> activities,

            @NotBlank(message = "자기소개서를 입력해 주세요")
            @Size(max = 5000, message = "자기소개서는 5000자 이내로 입력해 주세요")
            String coverLetter,

            // 값을 안 보내면(null) 비공개로 처리한다
            Boolean isPublic
    ) {
        // 요청 → 엔티티 (작성자는 요청 본문이 아니라 로그인한 회원으로 넣는다)
        public Resume toEntity(Member member) {
            List<Career> careerList = map(careers, CareerItem::toEmbeddable);
            return Resume.builder()
                    .member(member)
                    .title(title)
                    .careerType(careerType)
                    .desiredJob(desiredJob)
                    .desiredLocation(blankToNull(desiredLocation))
                    .employmentType(blankToNull(employmentType))
                    .desiredSalary(blankToNull(desiredSalary))
                    .skills(skills)
                    .portfolioUrl(blankToNull(portfolioUrl))
                    .educations(map(educations, EducationItem::toEmbeddable))
                    .careers(careerList)
                    .careerYears(Resume.calcCareerYears(careerList))
                    .certificates(map(certificates, CertificateItem::toEmbeddable))
                    .activities(map(activities, ActivityItem::toEmbeddable))
                    .coverLetter(coverLetter)
                    .isPublic(Boolean.TRUE.equals(isPublic))
                    .build();
        }
    }

    // ===== 응답 =====
    public record Response(
            Long id,
            String title,
            CareerType careerType,
            Integer careerYears,
            String desiredJob,
            String desiredLocation,
            String employmentType,
            String desiredSalary,
            String skills,
            String portfolioUrl,
            List<EducationItem> educations,
            List<CareerItem> careers,
            List<CertificateItem> certificates,
            List<ActivityItem> activities,
            String coverLetter,
            Boolean isPublic,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static Response from(Resume r) {
            return new Response(
                    r.getId(),
                    r.getTitle(),
                    r.getCareerType(),
                    r.getCareerYears(),
                    r.getDesiredJob(),
                    r.getDesiredLocation(),
                    r.getEmploymentType(),
                    r.getDesiredSalary(),
                    r.getSkills(),
                    r.getPortfolioUrl(),
                    map(r.getEducations(), EducationItem::from),
                    map(r.getCareers(), CareerItem::from),
                    map(r.getCertificates(), CertificateItem::from),
                    map(r.getActivities(), ActivityItem::from),
                    r.getCoverLetter(),
                    r.isPublic(),
                    r.getCreatedAt(),
                    r.getUpdatedAt());
        }
    }

    // ===== 여러 줄 항목 (요청·응답 공용) =====

    public record EducationItem(
            @NotBlank(message = "학교 구분을 선택해 주세요") @Size(max = 20) String schoolType,
            @NotBlank(message = "학교명을 입력해 주세요") @Size(max = 100) String schoolName,
            @Size(max = 100) String major,
            @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) String startDate,
            @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) String endDate,
            @NotBlank(message = "졸업 상태를 선택해 주세요") @Size(max = 20) String graduationStatus,
            @Size(max = 20) String gpa
    ) {
        Education toEmbeddable() {
            return new Education(schoolType, schoolName, blankToNull(major), blankToNull(startDate),
                    blankToNull(endDate), graduationStatus, blankToNull(gpa));
        }

        static EducationItem from(Education e) {
            return new EducationItem(e.getSchoolType(), e.getSchoolName(), e.getMajor(),
                    e.getStartDate(), e.getEndDate(), e.getGraduationStatus(), e.getGpa());
        }
    }

    public record CareerItem(
            @NotBlank(message = "회사명을 입력해 주세요") @Size(max = 100) String companyName,
            @Size(max = 50) String department,
            @Size(max = 50) String position,
            @NotBlank(message = "입사 년월을 입력해 주세요")
            @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) String startDate,
            @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) String endDate,
            Boolean currentlyEmployed,
            @Size(max = 2000, message = "담당 업무는 2000자 이내로 입력해 주세요") String duties
    ) {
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

    public record CertificateItem(
            @NotBlank(message = "자격증·어학 이름을 입력해 주세요") @Size(max = 100) String name,
            @Size(max = 100) String issuer,
            @Size(max = 30) String score,
            @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) String acquiredDate
    ) {
        Certificate toEmbeddable() {
            return new Certificate(name, blankToNull(issuer), blankToNull(score), blankToNull(acquiredDate));
        }

        static CertificateItem from(Certificate c) {
            return new CertificateItem(c.getName(), c.getIssuer(), c.getScore(), c.getAcquiredDate());
        }
    }

    public record ActivityItem(
            @NotBlank(message = "활동 구분을 선택해 주세요") @Size(max = 20) String activityType,
            @NotBlank(message = "활동명을 입력해 주세요") @Size(max = 100) String name,
            @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) String startDate,
            @Pattern(regexp = YEAR_MONTH, message = YEAR_MONTH_MSG) String endDate,
            @Size(max = 2000, message = "활동 내용은 2000자 이내로 입력해 주세요") String description
    ) {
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

    // null 목록은 빈 목록으로, 각 항목을 f 로 변환
    private static <A, B> List<B> map(List<A> list, Function<A, B> f) {
        if (list == null) return new ArrayList<>();
        return new ArrayList<>(list.stream().map(f).toList());
    }

    // 채용담당자가 보는 공개 이력서: 이력서 + 작성자 이름
    public record PublicResponse(
            String ownerName,
            Response resume
    ) {
        public static PublicResponse from(Resume r) {
            return new PublicResponse(r.getMember().getName(), Response.from(r));
        }
    }
}
