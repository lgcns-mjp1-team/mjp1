package com.mjp1team.mjp1.service;

import com.mjp1team.mjp1.dto.posting.JobPostingDTO;
import com.mjp1team.mjp1.dto.search.PageResponse;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import org.springframework.data.domain.Pageable;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.PostingStatus;
import com.mjp1team.mjp1.exception.BusinessException;
import com.mjp1team.mjp1.exception.ErrorCode;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import com.mjp1team.mjp1.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 채용공고 비즈니스 로직
 * - memberId 는 로그인 토큰에서 꺼낸 값 (사용자가 직접 보낸 값을 믿지 않기 위해)
 * - 오류는 팀 공통 예외(BusinessException + ErrorCode)로 던진다
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobPostingService {

    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;
    private final MemberRepository memberRepository;

    // 등록: 로그인한 채용담당자를 작성자로 넣어 저장한다
    @Transactional
    public JobPostingDTO.Response createJobPosting(Long memberId, JobPostingDTO.Request request) {
        Member recruiter = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        JobPosting jobPosting = JobPosting.builder()
                .recruiter(recruiter)
                .companyName(request.companyName())
                .title(request.title())
                .jobCategory(request.jobCategory())
                .requiredSkills(request.requiredSkills())
                .minCareerYears(request.minCareerYears())
                .location(request.location())
                .description(request.description())
                .deadline(request.deadline())
                .build();

        JobPosting saved = jobPostingRepository.save(jobPosting);
        return JobPostingDTO.Response.from(saved);
    }

    // 조회: 공고 작성자가 볼 때만 지원자 수를 함께 준다
    public JobPostingDTO.Response getJobPosting(Long memberId, Long jobPostingId) {
        JobPosting jobPosting = findJobPosting(jobPostingId);
        Long applicantCount = jobPosting.isOwner(memberId)
                ? applicationRepository.countByJobPostingId(jobPostingId)
                : null;
        return JobPostingDTO.Response.from(jobPosting, applicantCount);
    }

    // 내 공고 목록 (로그인한 채용담당자가 올린 공고만, 페이징)
    // status: ALL(전체) / OPEN(모집 중) / CLOSED(마감 + 기간 만료)
    public PageResponse<JobPostingDTO.Response> getMyJobPostings(Long memberId, String status, Pageable pageable) {
        LocalDate today = LocalDate.now();
        Page<JobPosting> postings = switch (status) {
            case "OPEN" -> jobPostingRepository.findByRecruiterIdAndStatusAndDeadlineGreaterThanEqual(
                    memberId, PostingStatus.OPEN, today, pageable);
            case "CLOSED" -> jobPostingRepository.findClosedByRecruiterId(
                    memberId, PostingStatus.CLOSED, today, pageable);
            default -> jobPostingRepository.findByRecruiterId(memberId, pageable);   // ALL
        };
        Map<Long, Long> counts = countApplicants(postings.getContent());   // 이 페이지 공고들의 지원자 수
        return PageResponse.from(postings.map(
                posting -> JobPostingDTO.Response.from(posting, counts.getOrDefault(posting.getId(), 0L))));
    }

    // 수정: 작성자 본인만, 마감된 공고는 수정 불가
    // 조회한 엔티티의 값을 바꾸면 트랜잭션이 끝날 때 UPDATE 가 실행된다 (변경 감지)
    @Transactional
    public JobPostingDTO.Response updateJobPosting(Long memberId, Long jobPostingId,
                                                   JobPostingDTO.Request request) {
        JobPosting jobPosting = findJobPosting(jobPostingId);           // 없으면 404

        if (!jobPosting.isOwner(memberId)) {                            // 남의 공고면 403
            throw new BusinessException(ErrorCode.JOB_POSTING_FORBIDDEN);
        }
        if (jobPosting.getStatus() == PostingStatus.CLOSED) {           // 마감된 공고면 409
            throw new BusinessException(ErrorCode.JOB_POSTING_CLOSED);
        }

        jobPosting.update(
                request.companyName(),
                request.title(),
                request.jobCategory(),
                request.requiredSkills(),
                request.minCareerYears(),
                request.location(),
                request.description(),
                request.deadline()
        );
        return JobPostingDTO.Response.from(jobPosting);
    }

    // 마감: 작성자 본인만. 삭제 대신 상태를 CLOSED 로 바꾼다 (지원 내역 보존)
    @Transactional
    public JobPostingDTO.Response closeJobPosting(Long memberId, Long jobPostingId) {
        JobPosting jobPosting = findJobPosting(jobPostingId);           // 없으면 404

        if (!jobPosting.isOwner(memberId)) {                            // 남의 공고면 403
            throw new BusinessException(ErrorCode.JOB_POSTING_FORBIDDEN);
        }

        jobPosting.close();                                             // 변경 감지로 UPDATE
        return JobPostingDTO.Response.from(jobPosting);
    }

    // 공고 여러 개의 지원자 수를 { 공고id → 지원자 수 } 로 만든다
    private Map<Long, Long> countApplicants(List<JobPosting> postings) {
        if (postings.isEmpty()) {
            return Map.of();   // 공고가 없으면 쿼리를 보내지 않는다
        }
        List<Long> ids = postings.stream().map(JobPosting::getId).toList();
        return applicationRepository.countApplicantsByJobPostingIds(ids).stream()
                .collect(Collectors.toMap(
                        ApplicationRepository.ApplicantCount::getJobPostingId,
                        ApplicationRepository.ApplicantCount::getApplicantCount));
    }

    // 공고 찾기 (없으면 404)
    private JobPosting findJobPosting(Long jobPostingId) {
        return jobPostingRepository.findById(jobPostingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.JOB_POSTING_NOT_FOUND));
    }
}