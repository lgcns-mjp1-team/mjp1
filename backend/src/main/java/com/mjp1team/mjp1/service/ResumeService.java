package com.mjp1team.mjp1.service;

import com.mjp1team.mjp1.dto.resume.ResumeDTO;
import com.mjp1team.mjp1.entity.*;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import com.mjp1team.mjp1.repository.MemberRepository;
import com.mjp1team.mjp1.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import com.mjp1team.mjp1.exception.BusinessException;
import com.mjp1team.mjp1.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 이력서 비즈니스 로직
 * - "내 이력서"만 다루므로 모든 메서드는 로그인 사용자 기준으로 동작한다 (소유자 검증)
 * - 오류는 팀 공통 예외(BusinessException + ErrorCode)로 던진다 → GlobalExceptionHandler 가 응답으로 바꿔 줌
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // 기본은 읽기 전용, 저장·수정·삭제 메서드만 따로 @Transactional
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final MemberRepository memberRepository;
    private final ApplicationRepository applicationRepository;

    // 등록: 회원당 1개만 허용
    @Transactional
    public ResumeDTO.Response createMyResume(Long memberId, ResumeDTO.Request request) {
        if (resumeRepository.existsByMemberId(memberId)) {
            throw new BusinessException(ErrorCode.RESUME_ALREADY_EXISTS);
        }
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        Resume saved = resumeRepository.save(request.toEntity(member));
        return ResumeDTO.Response.from(saved);
    }

    // 조회
    public ResumeDTO.Response getMyResume(Long memberId) {
        return ResumeDTO.Response.from(findMyResume(memberId));
    }

    // 공개 이력서 조회 (채용담당자용). 비공개 이력서는 없는 것처럼 404
    public ResumeDTO.PublicResponse getPublicResume(Long resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .filter(Resume::isPublic)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESUME_NOT_FOUND));
        return ResumeDTO.PublicResponse.from(resume);
    }

    // 수정: 조회한 엔티티의 값을 바꾸면 트랜잭션이 끝날 때 UPDATE 가 실행된다 (변경 감지)
    @Transactional
    public ResumeDTO.Response updateMyResume(Long memberId, ResumeDTO.Request request) {
        Resume resume = findMyResume(memberId);
        resume.update(request.toEntity(resume.getMember()));
        return ResumeDTO.Response.from(resume);
    }

    // 삭제 (학력·경력 등 딸린 목록도 같이 지워진다)
    @Transactional
    public void deleteMyResume(Long memberId) {
        Resume resume = findMyResume(memberId);
        // 지원 내역이 이 이력서를 가리키고 있으면 지울 수 없다 (회사가 받은 지원서가 사라지면 안 됨)
        if (applicationRepository.existsByResumeId(resume.getId())) {
            throw new BusinessException(ErrorCode.RESUME_HAS_APPLICATIONS);
        }
        resumeRepository.delete(resume);
    }

    // ===== 다른 기능에 제공하는 메서드 =====

    // 지원 기능용: 이력서가 있는지 확인
    public boolean hasResume(Long memberId) {
        return resumeRepository.existsByMemberId(memberId);
    }

    // AI 추천(구직자 → 공고 추천)·챗봇 @Tool 용: 내 이력서를 한 덩어리 글로
    public String getMyResumeText(Long memberId) {
        return toText(findMyResume(memberId));
    }

    // AI 추천(채용자 → 인재 추천)용: 공개 이력서 전체
    public List<ResumeDTO.Response> getPublicResumes() {
        return resumeRepository.findAllPublic().stream()
                .map(ResumeDTO.Response::from)
                .toList();
    }

    // ===== 내부 메서드 =====

    private Resume findMyResume(Long memberId) {
        return resumeRepository.findByMemberId(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESUME_NOT_FOUND));
    }

    // AI 에 넘길 때 읽기 쉬운 글로 바꾼다
    private String toText(Resume r) {
        String educations = r.getEducations().stream()
                .map(e -> "%s %s %s (%s)".formatted(e.getSchoolType(), e.getSchoolName(),
                        nvl(e.getMajor()), e.getGraduationStatus()))
                .collect(Collectors.joining(", "));
        String careers = r.getCareers().stream()
                .map(c -> "%s %s (%s~%s) %s".formatted(c.getCompanyName(), nvl(c.getPosition()),
                        c.getStartDate(), c.isCurrentlyEmployed() ? "재직중" : nvl(c.getEndDate()),
                        nvl(c.getDuties())))
                .collect(Collectors.joining(" / "));
        String certificates = r.getCertificates().stream()
                .map(c -> c.getScore() == null ? c.getName() : c.getName() + " " + c.getScore())
                .collect(Collectors.joining(", "));
        String activities = r.getActivities().stream()
                .map(a -> "[%s] %s %s".formatted(a.getActivityType(), a.getName(), nvl(a.getDescription())))
                .collect(Collectors.joining(" / "));

        return """
                구분: %s
                희망 직무: %s / 희망 지역: %s / 고용형태: %s
                기술 스택: %s
                학력: %s
                경력: %s
                자격증·어학: %s
                활동·교육: %s
                자기소개서: %s""".formatted(
                r.getCareerType() == CareerType.NEW ? "신입" : "경력",
                r.getDesiredJob(), nvl(r.getDesiredLocation()), nvl(r.getEmploymentType()),
                r.getSkills(), orDash(educations), orDash(careers), orDash(certificates),
                orDash(activities), r.getCoverLetter());
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    private static String orDash(String s) {
        return s.isBlank() ? "-" : s;
    }
}
