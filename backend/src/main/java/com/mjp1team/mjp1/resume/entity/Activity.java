package com.mjp1team.mjp1.resume.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 인턴·대외활동·교육이수 한 줄 (resume_activities 테이블에 저장)
 * - 예: 교육이수 / LG CNS AM Inspire Camp / 2026-10 ~ 2027-04
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Activity {

    @Column(name = "activity_type", nullable = false, length = 20)
    private String activityType;    // 인턴 / 대외활동 / 교육이수 / 프로젝트 / 수상

    @Column(nullable = false, length = 100)
    private String name;            // 활동·기관 이름

    @Column(name = "start_date", length = 7)
    private String startDate;

    @Column(name = "end_date", length = 7)
    private String endDate;

    @Column(columnDefinition = "TEXT")
    private String description;     // 활동 내용
}
