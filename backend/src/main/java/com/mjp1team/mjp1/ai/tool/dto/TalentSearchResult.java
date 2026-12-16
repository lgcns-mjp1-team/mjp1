package com.mjp1team.mjp1.ai.tool.dto;

import java.util.List;

// 인재 검색 결과. 결과가 없거나 권한이 없으면 message 로 안내한다
public record TalentSearchResult(
        long totalCount,
        List<TalentSummary> talents,
        String message
) {
    public static TalentSearchResult of(long totalCount, List<TalentSummary> talents) {
        return new TalentSearchResult(totalCount, talents, null);
    }

    public static TalentSearchResult message(String message) {
        return new TalentSearchResult(0, List.of(), message);
    }
}
