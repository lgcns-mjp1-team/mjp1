package com.mjp1team.mjp1.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 지원 상태. 구직자가 지원하면 APPLIED, 이후 채용담당자가 결과를 바꾼다
@Getter
@RequiredArgsConstructor
public enum ApplicationStatus {
    APPLIED("지원완료"),
    PASSED("서류합격"),
    REJECTED("불합격");

    private final String label;   // 화면·챗봇에 보여 줄 한글 이름
}
