package com.mjp1team.mjp1.repository;

import com.mjp1team.mjp1.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    // 내 이력서 조회 (회원 1명당 1개)
    // findByMemberId = 메서드 이름으로 member.id 조건을 만들어 준다
    Optional<Resume> findByMemberId(Long memberId);

    // 이미 이력서가 있는지 확인 (중복 등록 방지)
    boolean existsByMemberId(Long memberId);

    // AI 인재 추천용: 공개된 이력서 전체
    @Query("SELECT r FROM Resume r WHERE r.isPublic = true")
    List<Resume> findAllPublic();
}
