package com.linkedInClone.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedItem {
    private Long postId;
    private Long userId;
    private String userFirstName;
    private String userLastName;
    private String userHeadline;
    private String userProfileImageUrl;
    private String content;
    private String imageUrl;
    private Long likeCount;
    private Long commentCount;
    private LocalDateTime createdAt;
    private Boolean isLikedByCurrentUser;
}

