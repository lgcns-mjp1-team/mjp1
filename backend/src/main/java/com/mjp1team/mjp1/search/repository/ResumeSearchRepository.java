package com.mjp1team.mjp1.search.repository;

import com.mjp1team.mjp1.resume.entity.Resume;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResumeSearchRepository extends JpaRepository<Resume, Long> {

    @Query(
        value = """
            SELECT r FROM Resume r
            JOIN FETCH r.member m
            WHERE r.isPublic = true
              AND (:keyword IS NULL
                   OR LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) ESCAPE '\\'
                   OR LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')) ESCAPE '\\')
              AND (:skill IS NULL
                   OR LOWER(r.skills) LIKE LOWER(CONCAT('%', :skill, '%')) ESCAPE '\\')
              AND (:minCareer IS NULL OR r.careerYears >= :minCareer)
            """,
        countQuery = """
            SELECT COUNT(r) FROM Resume r
            JOIN r.member m
            WHERE r.isPublic = true
              AND (:keyword IS NULL
                   OR LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) ESCAPE '\\'
                   OR LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')) ESCAPE '\\')
              AND (:skill IS NULL
                   OR LOWER(r.skills) LIKE LOWER(CONCAT('%', :skill, '%')) ESCAPE '\\')
              AND (:minCareer IS NULL OR r.careerYears >= :minCareer)
            """
    )
    Page<Resume> searchPublicResumes(
            @Param("keyword") String keyword,
            @Param("skill") String skill,
            @Param("minCareer") Integer minCareer,
            Pageable pageable
    );
}