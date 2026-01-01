package com.linkedInClone.controller;

import com.linkedInClone.model.Connection;
import com.linkedInClone.service.ConnectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/connections")
@RequiredArgsConstructor
public class ConnectionController {
    private final ConnectionService connectionService;
    
    @PostMapping("/request")
    public ResponseEntity<Connection> sendConnectionRequest(
            @RequestHeader("X-User-Id") Long fromUserId,
            @RequestParam Long toUserId) {
        Connection connection = connectionService.sendConnectionRequest(fromUserId, toUserId);
        return ResponseEntity.ok(connection);
    }
    
    @PostMapping("/{connectionId}/accept")
    public ResponseEntity<Connection> acceptConnection(
            @PathVariable Long connectionId,
            @RequestHeader("X-User-Id") Long userId) {
        Connection connection = connectionService.acceptConnection(connectionId, userId);
        return ResponseEntity.ok(connection);
    }
    
    @PostMapping("/{connectionId}/reject")
    public ResponseEntity<Void> rejectConnection(
            @PathVariable Long connectionId,
            @RequestHeader("X-User-Id") Long userId) {
        connectionService.rejectConnection(connectionId, userId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/pending")
    public ResponseEntity<List<Connection>> getPendingConnections(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(connectionService.getPendingConnections(userId));
    }
}

