package com.mjp1team.mjp1.resume.service;

import com.mjp1team.mjp1.resume.dto.ResumeDTO;
import com.mjp1team.mjp1.resume.entity.*;
import com.mjp1team.mjp1.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 이력서 비즈니스 로직
 * - "내 이력서"만 다루므로 모든 메서드는 로그인 사용자 기준으로 동작한다 (소유자 검증)
 * - 오류는 임시로 ResponseStatusException 을 쓰고, 팀 공통 예외(ErrorCode)가 나오면 바꾼다
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // 기본은 읽기 전용, 저장·수정·삭제 메서드만 따로 @Transactional
public class ResumeService {

    private final ResumeRepository resumeRepository;

    // 등록: 회원당 1개만 허용
    @Transactional
    public ResumeDTO.Response createMyResume(Long userId, ResumeDTO.Request request) {
        if (resumeRepository.existsByUserId(userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 이력서가 있습니다");
        }
        Resume saved = resumeRepository.save(request.toEntity(userId));
        return ResumeDTO.Response.fromEntity(saved);
    }

    // 조회
    public ResumeDTO.Response getMyResume(Long userId) {
        return ResumeDTO.Response.fromEntity(findMyResume(userId));
    }

    // 수정: 조회한 엔티티의 값을 바꾸면 트랜잭션이 끝날 때 UPDATE 가 실행된다 (변경 감지)
    @Transactional
    public ResumeDTO.Response updateMyResume(Long userId, ResumeDTO.Request request) {
        Resume resume = findMyResume(userId);
        resume.update(request.toEntity(userId));
        return ResumeDTO.Response.fromEntity(resume);
    }

    // 삭제 (학력·경력 등 딸린 목록도 같이 지워진다)
    @Transactional
    public void deleteMyResume(Long userId) {
        resumeRepository.delete(findMyResume(userId));
    }

    // ===== 다른 기능에 제공하는 메서드 =====

    // 지원 기능용: 이력서가 있는지 확인
    public boolean hasResume(Long userId) {
        return resumeRepository.existsByUserId(userId);
    }

    // AI 추천(구직자 → 공고 추천)·챗봇 @Tool 용: 내 이력서를 한 덩어리 글로
    public String getMyResumeText(Long userId) {
        return toText(findMyResume(userId));
    }

    // AI 추천(채용자 → 인재 추천)용: 공개 이력서 전체
    public List<ResumeDTO.Response> getPublicResumes() {
        return resumeRepository.findAllPublic().stream()
                .map(ResumeDTO.Response::fromEntity)
                .toList();
    }

    // ===== 내부 메서드 =====

    private Resume findMyResume(Long userId) {
        return resumeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "등록된 이력서가 없습니다"));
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
