package com.mjp1team.mjp1.resume.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 자격증·어학 한 줄 (resume_certificates 테이블에 저장)
 * - 어학 점수(TOEIC 850 등)도 여기에 같이 적는다
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Certificate {

    @Column(nullable = false, length = 100)
    private String name;            // 정보처리기사, TOEIC

    @Column(length = 100)
    private String issuer;          // 발행처 (한국산업인력공단, ETS)

    @Column(length = 30)
    private String score;           // 점수·급수 (어학이면 850, 자격증이면 비워도 됨)

    @Column(name = "acquired_date", length = 7)
    private String acquiredDate;    // 취득 년월
}
