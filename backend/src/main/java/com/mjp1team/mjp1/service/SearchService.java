package com.mjp1team.mjp1.service;

import com.mjp1team.mjp1.dto.search.JobSummaryResponse;
import com.mjp1team.mjp1.dto.search.PageResponse;
import com.mjp1team.mjp1.dto.search.ResumeSummaryResponse;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.repository.JobSearchRepository;
import com.mjp1team.mjp1.repository.ResumeSearchRepository;
import com.mjp1team.mjp1.util.PageableUtils;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchService {

    private static final Set<String> JOB_SORT_FIELDS = Set.of("id", "createdAt", "deadline", "minCareerYears");
    private static final Set<String> RESUME_SORT_FIELDS = Set.of("id", "createdAt", "updatedAt", "careerYears");

    private final JobSearchRepository jobSearchRepository;
    private final ResumeSearchRepository resumeSearchRepository;

    public PageResponse<JobSummaryResponse> searchJobs(
            String keyword,
            String skill,
            String location,
            Integer maxCareer,
            int page,
            int size,
            String sort
    ) {
        Pageable pageable = PageableUtils.createSafePageable(page, size, sort, JOB_SORT_FIELDS, "createdAt");
        Page<JobSummaryResponse> result = jobSearchRepository
                .searchJobs(keyword, skill, location, maxCareer, pageable)
                .map(j -> new JobSummaryResponse(
                        j.getId(),
                        j.getCompanyName(),
                        j.getTitle(),
                        parseSkills(j.getRequiredSkills()),
                        j.getMinCareerYears(),
                        j.getLocation(),
                        j.getDeadline()
                ));
        return PageResponse.from(result);
    }

    public PageResponse<ResumeSummaryResponse> searchResumes(
            String keyword,
            String skill,
            Integer minCareer,
            int page,
            int size,
            String sort
    ) {
        Pageable pageable = PageableUtils.createSafePageable(page, size, sort, RESUME_SORT_FIELDS, "updatedAt");
        Page<ResumeSummaryResponse> result = resumeSearchRepository
                .searchPublicResumes(keyword, skill, minCareer, pageable)
                .map(r -> new ResumeSummaryResponse(
                        r.getId(),
                        (r.getMember() != null) ? r.getMember().getName() : null,
                        r.getTitle(),
                        parseSkills(r.getSkills()),
                        r.getCareerYears(),
                        resolveLocation(r),
                        resolveUpdatedAt(r)
                ));
        return PageResponse.from(result);
    }

    private List<String> parseSkills(String rawSkills) {
        if (rawSkills == null || rawSkills.isBlank()) {
            return List.of();
        }
        return Arrays.stream(rawSkills.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private String resolveLocation(Resume resume) {
        if (resume == null) {
            return null;
        }
        return resume.getDesiredLocation();
    }

    private LocalDateTime resolveUpdatedAt(Resume resume) {
        if (resume == null) {
            return null;
        }
        return null;
    }
}