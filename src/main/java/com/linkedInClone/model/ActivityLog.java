package com.linkedInClone.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "activity_logs", indexes = @Index(name = "idx_user_created", columnList = "user_id,created_at"))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType activityType;
    
    @Column(nullable = false)
    private String description;
    
    private String entityType; // POST, CONNECTION, JOB, etc.
    
    private Long entityId;
    
    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON string for additional data
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    public enum ActivityType {
        POST_CREATED, POST_LIKED, POST_COMMENTED, CONNECTION_REQUESTED, 
        CONNECTION_ACCEPTED, JOB_APPLIED, PROFILE_UPDATED, JOB_POSTED
    }
}

