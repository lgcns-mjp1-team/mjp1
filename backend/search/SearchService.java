package com.mjp1team.mjp1.search.service;

import com.mjp1team.mjp1.search.dto.JobSummaryResponse;
import com.mjp1team.mjp1.search.dto.PageResponse;
import com.mjp1team.mjp1.search.dto.ResumeSummaryResponse;
import com.mjp1team.mjp1.search.repository.JobSearchRepository;
import com.mjp1team.mjp1.search.repository.ResumeSearchRepository;
import com.mjp1team.mjp1.search.util.PageableUtils;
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

    private static final Set<String> JOB_SORT_FIELDS = Set.of("id", "createdAt", "deadline", "careerYears");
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

        String normalizedKeyword = normalizeLikeParam(keyword);
        String normalizedSkill = normalizeLikeParam(skill);
        String normalizedLocation = normalizeLikeParam(location);

        Page<JobSummaryResponse> result = jobSearchRepository
                .searchJobs(normalizedKeyword, normalizedSkill, normalizedLocation, maxCareer, pageable)
                .map(j -> new JobSummaryResponse(
                        j.getId(),
                        j.getCompanyName(),
                        j.getTitle(),
                        j.getRequiredSkills(),
                        j.getCareerYears(),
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

        String normalizedKeyword = normalizeLikeParam(keyword);
        String normalizedSkill = normalizeLikeParam(skill);

        Page<ResumeSummaryResponse> result = resumeSearchRepository
                .searchPublicResumes(normalizedKeyword, normalizedSkill, minCareer, pageable)
                .map(r -> new ResumeSummaryResponse(
                        r.getId(),
                        r.getMember() != null ? r.getMember().getName() : null,
                        r.getTitle(),
                        r.getSkills(),
                        r.getCareerYears()
                ));
        return PageResponse.from(result);
    }

    private String normalizeLikeParam(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}