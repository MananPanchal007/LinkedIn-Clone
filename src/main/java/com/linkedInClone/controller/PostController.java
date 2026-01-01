package com.linkedInClone.controller;

import com.linkedInClone.dto.CreatePostRequest;
import com.linkedInClone.dto.PostDTO;
import com.linkedInClone.model.Comment;
import com.linkedInClone.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;
    
    @PostMapping
    public ResponseEntity<PostDTO> createPost(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreatePostRequest request) {
        PostDTO post = postService.createPost(userId, request.getContent(), request.getImageUrl());
        return ResponseEntity.ok(post);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PostDTO> getPost(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return postService.getPostById(id, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<PostDTO>> getUserPosts(
            @PathVariable Long userId,
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            Pageable pageable) {
        return ResponseEntity.ok(postService.getPostsByUser(userId, currentUserId, pageable));
    }
    
    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> likePost(
            @PathVariable Long postId,
            @RequestHeader("X-User-Id") Long userId) {
        postService.likePost(userId, postId);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{postId}/like")
    public ResponseEntity<Void> unlikePost(
            @PathVariable Long postId,
            @RequestHeader("X-User-Id") Long userId) {
        postService.unlikePost(userId, postId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{postId}/comments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Long postId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody String content) {
        Comment comment = postService.addComment(userId, postId, content);
        return ResponseEntity.ok(comment);
    }
}

