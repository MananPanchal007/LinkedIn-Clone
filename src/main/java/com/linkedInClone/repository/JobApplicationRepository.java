package com.linkedInClone.repository;

import com.linkedInClone.model.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    Optional<JobApplication> findByUserIdAndJobId(Long userId, Long jobId);
    Page<JobApplication> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Page<JobApplication> findByJobIdOrderByCreatedAtDesc(Long jobId, Pageable pageable);
}

