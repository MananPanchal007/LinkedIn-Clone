package com.linkedInClone.service;

import com.linkedInClone.model.Job;
import com.linkedInClone.model.JobApplication;
import com.linkedInClone.model.User;
import com.linkedInClone.model.ActivityLog;
import com.linkedInClone.repository.JobRepository;
import com.linkedInClone.repository.JobApplicationRepository;
import com.linkedInClone.repository.UserRepository;
import com.linkedInClone.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JobService {
    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;
    private final ActivityLogRepository activityLogRepository;
    
    @Transactional
    @CacheEvict(value = "jobs", allEntries = true)
    public Job createJob(Long postedById, String title, String description, 
                        String company, String location, String employmentType, 
                        String experienceLevel) {
        User postedBy = userRepository.findById(postedById)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Job job = new Job();
        job.setPostedBy(postedBy);
        job.setTitle(title);
        job.setDescription(description);
        job.setCompany(company);
        job.setLocation(location);
        job.setEmploymentType(employmentType);
        job.setExperienceLevel(experienceLevel);
        job.setIsActive(true);
        
        Job savedJob = jobRepository.save(job);
        
        // Log activity
        logActivity(postedBy, ActivityLog.ActivityType.JOB_POSTED, 
                   "Posted a new job: " + title, "JOB", savedJob.getId());
        
        return savedJob;
    }
    
    @Cacheable(value = "jobs", key = "#jobId")
    public Optional<Job> getJobById(Long jobId) {
        return jobRepository.findById(jobId);
    }
    
    public Page<Job> getAllActiveJobs(Pageable pageable) {
        return jobRepository.findByIsActiveTrueOrderByCreatedAtDesc(pageable);
    }
    
    public Page<Job> searchJobs(String keyword, Pageable pageable) {
        return jobRepository.searchJobs(keyword, pageable);
    }
    
    @Transactional
    @CacheEvict(value = {"jobs", "jobApplications"}, allEntries = true)
    public JobApplication applyForJob(Long userId, Long jobId, String coverLetter) {
        if (jobApplicationRepository.findByUserIdAndJobId(userId, jobId).isPresent()) {
            throw new RuntimeException("Already applied for this job");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        if (!job.getIsActive()) {
            throw new RuntimeException("Job is no longer active");
        }
        
        JobApplication application = new JobApplication();
        application.setUser(user);
        application.setJob(job);
        application.setCoverLetter(coverLetter);
        application.setStatus(JobApplication.ApplicationStatus.PENDING);
        
        JobApplication savedApplication = jobApplicationRepository.save(application);
        
        // Log activity
        logActivity(user, ActivityLog.ActivityType.JOB_APPLIED, 
                   "Applied for job: " + job.getTitle(), "JOB", jobId);
        
        return savedApplication;
    }
    
    private void logActivity(User user, ActivityLog.ActivityType type, 
                            String description, String entityType, Long entityId) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActivityType(type);
        log.setDescription(description);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        activityLogRepository.save(log);
    }
}

