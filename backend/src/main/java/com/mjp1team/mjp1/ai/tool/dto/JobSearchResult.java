package com.mjp1team.mjp1.ai.tool.dto;

import java.util.List;

public record JobSearchResult(
        List<JobPostingSummary> postings,
        String message
) {
    public static JobSearchResult of(List<JobPostingSummary> postings) {
        return new JobSearchResult(postings, null);
    }

    public static JobSearchResult message(String message) {
        return new JobSearchResult(List.of(), message);
    }
}
