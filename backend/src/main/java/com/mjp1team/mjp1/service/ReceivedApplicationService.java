package com.mjp1team.mjp1.service;

import com.mjp1team.mjp1.dto.application.ReceivedApplicationResponse;
import com.mjp1team.mjp1.dto.search.PageResponse;
import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.ApplicationStatus;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 채용담당자 전체 지원자 목록
 * - 내 공고에 들어온 지원만 나온다 (소유자 검증은 쿼리의 recruiter.id 조건)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReceivedApplicationService {

    private final ApplicationRepository applicationRepository;

    public PageResponse<ReceivedApplicationResponse> getReceived(
            Long recruiterId, ApplicationStatus status, Pageable pageable) {
        Page<Application> page = (status == null)
                ? applicationRepository.findReceived(recruiterId, pageable)
                : applicationRepository.findReceivedByStatus(recruiterId, status, pageable);
        return PageResponse.from(page.map(ReceivedApplicationResponse::from));
    }
}
