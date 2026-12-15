package com.mjp1team.mjp1.repository;

import com.mjp1team.mjp1.entity.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {

}