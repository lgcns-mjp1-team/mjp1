package com.mjp1team.mjp1.service;

import com.mjp1team.mjp1.dto.application.ApplicantResponse;
import com.mjp1team.mjp1.dto.application.StatusChangeRequest;
import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.ApplicationStatus;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.exception.BusinessException;
import com.mjp1team.mjp1.exception.ErrorCode;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecruiterApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobPostingRepository jobPostingRepository;

    // 내 공고의 지원자 목록
    public Page<ApplicantResponse> getApplicants(Long recruiterId, Long postingId, Pageable pageable) {
        JobPosting posting = jobPostingRepository.findById(postingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.JOB_POSTING_NOT_FOUND));
        if (!posting.isOwner(recruiterId)) {
            throw new BusinessException(ErrorCode.JOB_POSTING_FORBIDDEN);
        }
        return applicationRepository.findApplicants(postingId, pageable).map(ApplicantResponse::from);
    }

    // 지원 상태 변경 (서류합격 / 불합격)
    @Transactional
    public ApplicantResponse changeStatus(Long recruiterId, Long applicationId, StatusChangeRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
        if (!application.getJobPosting().isOwner(recruiterId)) {
            throw new BusinessException(ErrorCode.JOB_POSTING_FORBIDDEN);
        }
        if (request.status() == ApplicationStatus.APPLIED) {
            throw new BusinessException(ErrorCode.APPLICATION_STATUS_INVALID);
        }
        if (application.getStatus() != ApplicationStatus.APPLIED) {
            throw new BusinessException(ErrorCode.APPLICATION_ALREADY_DECIDED);
        }
        application.changeStatus(request.status());
        return ApplicantResponse.from(application);
    }
}