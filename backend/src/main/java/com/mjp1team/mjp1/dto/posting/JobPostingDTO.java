package com.mjp1team.mjp1.dto.posting;

import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.PostingStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class JobPostingDTO {

    //등록 · 수정 요청 (입력 항목이 같으므로 하나로 사용한다)
    public record Request(
            @NotBlank(message = "회사명은 필수 입력 항목입니다")
            @Size(max = 100, message = "회사명은 100자를 넘을 수 없습니다")
            String companyName,

            @NotBlank(message = "공고 제목은 필수 입력 항목입니다")
            @Size(max = 100, message = "공고 제목은 100자를 넘을 수 없습니다")
            String title,

            @NotBlank(message = "직무는 필수 입력 항목입니다")
            @Size(max = 50, message = "직무는 50자를 넘을 수 없습니다")
            String jobCategory,

            @NotBlank(message = "요구 기술은 필수 입력 항목입니다")
            @Size(max = 500, message = "요구 기술은 500자를 넘을 수 없습니다")
            String requiredSkills,

            //숫자는 @NotBlank 가 아니라 @NotNull 로 검사한다
            @NotNull(message = "최소 경력은 필수 입력 항목입니다 (신입은 0)")
            @Min(value = 0, message = "최소 경력은 0년 이상이어야 합니다")
            Integer minCareerYears,

            @NotBlank(message = "근무 지역은 필수 입력 항목입니다")
            @Size(max = 50, message = "근무 지역은 50자를 넘을 수 없습니다")
            String location,

            @NotBlank(message = "상세 설명은 필수 입력 항목입니다")
            @Size(max = 5000, message = "상세 설명은 5000자를 넘을 수 없습니다")
            String description,

            @NotNull(message = "마감일은 필수 입력 항목입니다")
            @FutureOrPresent(message = "마감일은 오늘 이후 날짜여야 합니다")
            LocalDate deadline
    ) {
    }

    //공고 응답
    public record Response(
            Long id,
            Long recruiterId,
            String companyName,
            String title,
            String jobCategory,
            String requiredSkills,
            Integer minCareerYears,
            String location,
            String description,
            LocalDate deadline,
            PostingStatus status,
            boolean open,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Long applicantCount
    ) {

        // 엔티티 → 응답 DTO 변환 (지원자 수 없는 것)
        public static Response from(JobPosting jobPosting) {
            return from(jobPosting, null);
        }
        // 엔티티 → 응답 DTO 변환 (지원자 수 포함 하는 것 -> 내 공고 목록)
        public static Response from(JobPosting jobPosting, Long applicantCount) {
            return new Response(
                    jobPosting.getId(),
                    jobPosting.getRecruiter().getId(),
                    jobPosting.getCompanyName(),
                    jobPosting.getTitle(),
                    jobPosting.getJobCategory(),
                    jobPosting.getRequiredSkills(),
                    jobPosting.getMinCareerYears(),
                    jobPosting.getLocation(),
                    jobPosting.getDescription(),
                    jobPosting.getDeadline(),
                    jobPosting.getStatus(),
                    jobPosting.isOpen(),
                    jobPosting.getCreatedAt(),
                    jobPosting.getUpdatedAt(),
                    applicantCount
            );
        }
    }
}