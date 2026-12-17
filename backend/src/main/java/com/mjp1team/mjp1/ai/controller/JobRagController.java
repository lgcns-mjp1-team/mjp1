package com.mjp1team.mjp1.ai.controller;

import com.mjp1team.mjp1.ai.rag.JobRagService;
import com.mjp1team.mjp1.ai.rag.dto.JobRecommendationResponse;
import com.mjp1team.mjp1.dto.ApiResponse;
import com.mjp1team.mjp1.security.SecurityUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ai/jobs")
public class JobRagController {

    private final JobRagService jobRagService;

    public JobRagController(JobRagService jobRagService) {
        this.jobRagService = jobRagService;
    }

    // 구직자 전용 이력서 기반 맞춤형 채용공고 추천
    @PreAuthorize("hasRole('SEEKER')")
    @GetMapping("/recommend")
    public ResponseEntity<ApiResponse<List<JobRecommendationResponse>>> recommend() {

        Long memberId = SecurityUtil.getCurrentMemberId();

        return ResponseEntity.ok(ApiResponse.ok(jobRagService.recommend(memberId)));
    }
}
