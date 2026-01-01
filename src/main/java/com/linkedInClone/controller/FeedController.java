package com.linkedInClone.controller;

import com.linkedInClone.dto.PostDTO;
import com.linkedInClone.service.FeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {
    private final FeedService feedService;
    
    @GetMapping
    public ResponseEntity<Page<PostDTO>> getUserFeed(
            @RequestHeader("X-User-Id") Long userId,
            Pageable pageable) {
        return ResponseEntity.ok(feedService.getUserFeed(userId, pageable));
    }
}

