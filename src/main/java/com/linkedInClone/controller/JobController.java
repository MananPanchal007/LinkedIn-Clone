package com.linkedInClone.controller;

import com.linkedInClone.model.Job;
import com.linkedInClone.model.JobApplication;
import com.linkedInClone.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {
    private final JobService jobService;
    
    @PostMapping
    public ResponseEntity<Job> createJob(
            @RequestHeader("X-User-Id") Long postedById,
            @RequestBody Job jobRequest) {
        Job job = jobService.createJob(
                postedById,
                jobRequest.getTitle(),
                jobRequest.getDescription(),
                jobRequest.getCompany(),
                jobRequest.getLocation(),
                jobRequest.getEmploymentType(),
                jobRequest.getExperienceLevel()
        );
        return ResponseEntity.ok(job);
    }
    
    @GetMapping
    public ResponseEntity<Page<Job>> getAllJobs(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(jobService.searchJobs(search, pageable));
        }
        return ResponseEntity.ok(jobService.getAllActiveJobs(pageable));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {
        return jobService.getJobById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{jobId}/apply")
    public ResponseEntity<JobApplication> applyForJob(
            @PathVariable Long jobId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody(required = false) String coverLetter) {
        JobApplication application = jobService.applyForJob(userId, jobId, coverLetter);
        return ResponseEntity.ok(application);
    }
}

