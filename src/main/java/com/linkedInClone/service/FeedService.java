package com.linkedInClone.service;

import com.linkedInClone.dto.PostDTO;
import com.linkedInClone.model.Post;
import com.linkedInClone.repository.ConnectionRepository;
import com.linkedInClone.repository.PostRepository;
import com.linkedInClone.repository.PostLikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedService {
    private final PostRepository postRepository;
    private final ConnectionRepository connectionRepository;
    private final PostLikeRepository postLikeRepository;
    
    @Cacheable(value = "userFeeds", key = "#userId + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<PostDTO> getUserFeed(Long userId, Pageable pageable) {
        // Get connected user IDs
        List<Long> connectedUserIds = connectionRepository.findConnectedUserIds(userId);
        
        // Include the user's own posts
        connectedUserIds.add(userId);
        
        // If no connections, return user's own posts
        if (connectedUserIds.size() == 1) {
            return postRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                    .map(post -> convertToDTO(post, userId));
        }
        
        // Get posts from connections
        Page<Post> posts = postRepository.findByUserIdsOrderByCreatedAtDesc(connectedUserIds, pageable);
        
        List<PostDTO> postDTOs = posts.getContent().stream()
                .map(post -> convertToDTO(post, userId))
                .collect(Collectors.toList());
        
        return new PageImpl<>(postDTOs, pageable, posts.getTotalElements());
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
}

