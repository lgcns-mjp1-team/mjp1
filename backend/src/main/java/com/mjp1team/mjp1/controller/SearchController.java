package com.mjp1team.mjp1.controller;

import com.mjp1team.mjp1.dto.ApiResponse;
import com.mjp1team.mjp1.dto.search.JobSummaryResponse;
import com.mjp1team.mjp1.dto.search.PageResponse;
import com.mjp1team.mjp1.dto.search.ResumeSummaryResponse;
import com.mjp1team.mjp1.service.SearchService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<PageResponse<JobSummaryResponse>>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) @Min(0) Integer maxCareer,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort
    ) {
        return ResponseEntity.ok(
                ApiResponse.ok(
                        searchService.searchJobs(keyword, skill, location, maxCareer, page, size, sort)
                )
        );
    }

    @PreAuthorize("hasRole('RECRUITER')")
    @GetMapping("/resumes")
    public ResponseEntity<ApiResponse<PageResponse<ResumeSummaryResponse>>> searchResumes(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) @Min(0) Integer minCareer,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort
    ) {
        return ResponseEntity.ok(
                ApiResponse.ok(
                        searchService.searchResumes(keyword, skill, minCareer, page, size, sort)
                )
        );
    }
}