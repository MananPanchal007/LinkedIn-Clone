package com.linkedInClone.service;

import com.linkedInClone.dto.PostDTO;
import com.linkedInClone.model.*;
import com.linkedInClone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;
    private final ActivityLogRepository activityLogRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    private static final String POST_CREATED_TOPIC = "post-created";
    private static final String POST_LIKED_TOPIC = "post-liked";
    
    @Transactional
    @CacheEvict(value = {"userFeeds", "posts"}, allEntries = true)
    public PostDTO createPost(Long userId, String content, String imageUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Post post = new Post();
        post.setUser(user);
        post.setContent(content);
        post.setImageUrl(imageUrl);
        post.setLikeCount(0L);
        post.setCommentCount(0L);
        
        Post savedPost = postRepository.save(post);
        
        // Log activity
        logActivity(user, ActivityLog.ActivityType.POST_CREATED, 
                   "Created a new post", "POST", savedPost.getId());
        
        // Publish to Kafka for feed generation
        kafkaTemplate.send(POST_CREATED_TOPIC, savedPost.getId().toString(), savedPost);
        
        return convertToDTO(savedPost, userId);
    }
    
    @Cacheable(value = "posts", key = "#postId")
    public Optional<PostDTO> getPostById(Long postId, Long currentUserId) {
        return postRepository.findById(postId)
                .map(post -> convertToDTO(post, currentUserId));
    }
    
    public Page<PostDTO> getPostsByUser(Long userId, Long currentUserId, Pageable pageable) {
        return postRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(post -> convertToDTO(post, currentUserId));
    }
    
    @Transactional
    @CacheEvict(value = {"userFeeds", "posts"}, allEntries = true)
    public void likePost(Long userId, Long postId) {
        if (postLikeRepository.existsByUserIdAndPostId(userId, postId)) {
            throw new RuntimeException("Post already liked");
        }
        
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        PostLike like = new PostLike();
        like.setUser(user);
        like.setPost(post);
        postLikeRepository.save(like);
        
        post.setLikeCount(post.getLikeCount() + 1);
        postRepository.save(post);
        
        // Log activity
        logActivity(user, ActivityLog.ActivityType.POST_LIKED, 
                   "Liked a post", "POST", postId);
        
        // Publish to Kafka
        kafkaTemplate.send(POST_LIKED_TOPIC, postId.toString(), 
                          new PostLikeEvent(userId, postId));
    }
    
    @Transactional
    @CacheEvict(value = {"userFeeds", "posts"}, allEntries = true)
    public void unlikePost(Long userId, Long postId) {
        PostLike like = postLikeRepository.findByUserIdAndPostId(userId, postId)
                .orElseThrow(() -> new RuntimeException("Post not liked"));
        
        Post post = like.getPost();
        postLikeRepository.delete(like);
        
        post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
        postRepository.save(post);
    }
    
    @Transactional
    public Comment addComment(Long userId, Long postId, String content) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Comment comment = new Comment();
        comment.setUser(user);
        comment.setPost(post);
        comment.setContent(content);
        
        Comment savedComment = commentRepository.save(comment);
        
        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);
        
        // Log activity
        logActivity(user, ActivityLog.ActivityType.POST_COMMENTED, 
                   "Commented on a post", "POST", postId);
        
        return savedComment;
    }
    
    private PostDTO convertToDTO(Post post, Long currentUserId) {
        PostDTO dto = new PostDTO();
        dto.setId(post.getId());
        dto.setUserId(post.getUser().getId());
        dto.setUserFirstName(post.getUser().getFirstName());
        dto.setUserLastName(post.getUser().getLastName());
        dto.setUserHeadline(post.getUser().getHeadline());
        dto.setUserProfileImageUrl(post.getUser().getProfileImageUrl());
        dto.setContent(post.getContent());
        dto.setImageUrl(post.getImageUrl());
        dto.setLikeCount(post.getLikeCount());
        dto.setCommentCount(post.getCommentCount());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setIsLikedByCurrentUser(currentUserId != null && 
                                    postLikeRepository.existsByUserIdAndPostId(currentUserId, post.getId()));
        return dto;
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
    
    // Inner class for Kafka events
    public static class PostLikeEvent {
        private Long userId;
        private Long postId;
        
        public PostLikeEvent(Long userId, Long postId) {
            this.userId = userId;
            this.postId = postId;
        }
        
        public Long getUserId() { return userId; }
        public Long getPostId() { return postId; }
    }
}

