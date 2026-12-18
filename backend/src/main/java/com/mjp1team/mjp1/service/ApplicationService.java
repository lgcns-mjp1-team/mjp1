package com.mjp1team.mjp1.service;

import com.mjp1team.mjp1.dto.application.ApplicantResumeResponse;
import com.mjp1team.mjp1.dto.application.ApplicationDTO;
import com.mjp1team.mjp1.dto.resume.ResumeDTO;
import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.exception.BusinessException;
import com.mjp1team.mjp1.exception.ErrorCode;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import com.mjp1team.mjp1.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/**
 * 공고 지원 비즈니스 로직
 * - memberId 는 로그인 토큰에서 꺼낸 값만 쓴다
 * - 남의 지원 내역은 "없는 것"처럼 404 로 응답한다 (있는지 없는지도 알려 주지 않음)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobPostingRepository jobPostingRepository;
    private final ResumeRepository resumeRepository;
    private final JsonMapper jsonMapper;   // 이력서 → JSON 글자 변환 (스프링이 만들어 둔 것을 주입)

    // 지원하기
    @Transactional
    public ApplicationDTO.Response apply(Long memberId, Long jobPostingId) {
        JobPosting posting = jobPostingRepository.findById(jobPostingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.JOB_POSTING_NOT_FOUND));   // 404
        if (!posting.isOpen()) {
            throw new BusinessException(ErrorCode.APPLICATION_POSTING_CLOSED);              // 409 마감
        }
        Resume resume = resumeRepository.findByMemberId(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_RESUME_REQUIRED)); // 400
        if (applicationRepository.existsByResumeIdAndJobPostingId(resume.getId(), jobPostingId)) {
            throw new BusinessException(ErrorCode.APPLICATION_ALREADY_EXISTS);              // 409 중복
        }

        Application application = Application.builder()
                .resume(resume)
                .jobPosting(posting)
                .resumeTitle(resume.getTitle())
                .resumeSnapshot(jsonMapper.writeValueAsString(ResumeDTO.Response.from(resume)))
                .build();
        return ApplicationDTO.Response.from(applicationRepository.save(application));
    }

    // 내 지원 목록
    public List<ApplicationDTO.Response> getMyApplications(Long memberId) {
        return applicationRepository.findMyApplications(memberId).stream()
                .map(ApplicationDTO.Response::from)
                .toList();
    }

    // 내 지원 1건 + 지원 당시 이력서
    public ApplicationDTO.DetailResponse getMyApplication(Long memberId, Long applicationId) {
        Application application = findMyApplication(memberId, applicationId);
        ResumeDTO.Response snapshot =
                jsonMapper.readValue(application.getResumeSnapshot(), ResumeDTO.Response.class);
        return new ApplicationDTO.DetailResponse(ApplicationDTO.Response.from(application), snapshot);
    }

    // 지원자 이력서 조회 (채용담당자용): 내 공고에 들어온 지원만, 지원 당시 이력서로
    public ApplicantResumeResponse getApplicantResume(Long recruiterId, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
        JobPosting posting = application.getJobPosting();
        if (!posting.isOwner(recruiterId)) {
            throw new BusinessException(ErrorCode.JOB_POSTING_FORBIDDEN);                    // 403
        }
        ResumeDTO.Response snapshot =
                jsonMapper.readValue(application.getResumeSnapshot(), ResumeDTO.Response.class);
        return new ApplicantResumeResponse(
                application.getId(),
                posting.getId(),
                posting.getTitle(),
                application.getResume().getMember().getName(),
                application.getStatus(),
                application.getStatus().getLabel(),
                application.getCreatedAt(),
                snapshot);
    }

    // 지원 취소 (결과가 나오기 전까지만)
    @Transactional
    public void cancel(Long memberId, Long applicationId) {
        Application application = findMyApplication(memberId, applicationId);
        if (!application.isCancelable()) {
            throw new BusinessException(ErrorCode.APPLICATION_CANNOT_CANCEL);               // 409
        }
        applicationRepository.delete(application);   // 지우면 같은 공고에 다시 지원할 수 있다
    }

    // ===== 내부 메서드 =====

    private Application findMyApplication(Long memberId, Long applicationId) {
        return applicationRepository.findById(applicationId)
                .filter(a -> a.isOwnedBy(memberId))
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
    }
}
