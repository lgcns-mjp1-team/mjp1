package com.mjp1team.mjp1.resume.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 학력 한 줄 (resume_educations 테이블에 저장)
 * - @Embeddable: 따로 엔티티(id)를 만들지 않고 이력서에 "딸린 값"으로 저장한다
 * - 날짜는 사람인처럼 년.월만 받으므로 "2020-03" 형태 문자열로 저장한다
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Education {

    @Column(name = "school_type", nullable = false, length = 20)
    private String schoolType;      // 고등학교 / 대학(2,3년) / 대학교(4년) / 대학원

    @Column(name = "school_name", nullable = false, length = 100)
    private String schoolName;

    @Column(length = 100)
    private String major;           // 전공 (고등학교는 비워도 됨)

    @Column(name = "start_date", length = 7)
    private String startDate;       // 입학 년월 "2020-03"

    @Column(name = "end_date", length = 7)
    private String endDate;         // 졸업 년월 "2024-02"

    @Column(name = "graduation_status", nullable = false, length = 20)
    private String graduationStatus; // 졸업 / 졸업예정 / 재학중 / 휴학 / 중퇴

    @Column(length = 20)
    private String gpa;             // 학점 "3.8/4.5"
}
