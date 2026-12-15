package com.mjp1team.mjp1.resume.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 경력 한 줄 (resume_careers 테이블에 저장)
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Career {

    @Column(name = "company_name", nullable = false, length = 100)
    private String companyName;

    @Column(length = 50)
    private String department;      // 부서

    @Column(length = 50)
    private String position;        // 직급·직책 (사원, 대리, 팀장 ...)

    @Column(name = "start_date", nullable = false, length = 7)
    private String startDate;       // 입사 년월

    @Column(name = "end_date", length = 7)
    private String endDate;         // 퇴사 년월 (재직중이면 비움)

    @Column(name = "currently_employed", nullable = false)
    private boolean currentlyEmployed; // 재직중

    @Column(columnDefinition = "TEXT")
    private String duties;          // 담당 업무
}
