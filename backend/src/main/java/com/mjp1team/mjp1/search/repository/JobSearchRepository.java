package com.mjp1team.mjp1.search.repository;

import com.mjp1team.mjp1.job.entity.JobPosting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobSearchRepository extends JpaRepository<JobPosting, Long> {

    @Query("""
        SELECT j FROM JobPosting j
        WHERE (:keyword IS NULL
               OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) ESCAPE '\\'
               OR LOWER(j.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) ESCAPE '\\')
          AND (:skill IS NULL
               OR LOWER(j.requiredSkills) LIKE LOWER(CONCAT('%', :skill, '%')) ESCAPE '\\')
          AND (:location IS NULL
               OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')) ESCAPE '\\')
          AND (:maxCareer IS NULL OR j.careerYears <= :maxCareer)
        """)
    Page<JobPosting> searchJobs(
            @Param("keyword") String keyword,
            @Param("skill") String skill,
            @Param("location") String location,
            @Param("maxCareer") Integer maxCareer,
            Pageable pageable
    );
}