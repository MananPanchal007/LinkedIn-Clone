package com.linkedInClone.kafka;

import com.linkedInClone.model.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FeedConsumer {
    
    private static final String POST_CREATED_TOPIC = "post-created";
    private static final String POST_LIKED_TOPIC = "post-liked";
    
    @KafkaListener(topics = POST_CREATED_TOPIC, groupId = "feed-generation-group")
    public void consumePostCreated(Post post, Acknowledgment acknowledgment) {
        try {
            log.info("Received post created event: Post ID = {}", post.getId());
            // Here you can implement feed generation logic
            // For example, invalidate cache, update feed indexes, etc.
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing post created event", e);
        }
    }
    
    @KafkaListener(topics = POST_LIKED_TOPIC, groupId = "feed-generation-group")
    public void consumePostLiked(Object event, Acknowledgment acknowledgment) {
        try {
            log.info("Received post liked event: {}", event);
            // Process like event for feed ranking
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing post liked event", e);
        }
    }
}

