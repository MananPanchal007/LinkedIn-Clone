package com.linkedInClone.service;

import com.linkedInClone.model.Connection;
import com.linkedInClone.model.User;
import com.linkedInClone.model.ActivityLog;
import com.linkedInClone.repository.ConnectionRepository;
import com.linkedInClone.repository.UserRepository;
import com.linkedInClone.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConnectionService {
    private final ConnectionRepository connectionRepository;
    private final UserRepository userRepository;
    private final ActivityLogRepository activityLogRepository;
    
    @Transactional
    @CacheEvict(value = {"userConnections", "userFeeds"}, allEntries = true)
    public Connection sendConnectionRequest(Long fromUserId, Long toUserId) {
        if (fromUserId.equals(toUserId)) {
            throw new RuntimeException("Cannot connect to yourself");
        }
        
        if (connectionRepository.findByFromUserIdAndToUserId(fromUserId, toUserId).isPresent() ||
            connectionRepository.findByFromUserIdAndToUserId(toUserId, fromUserId).isPresent()) {
            throw new RuntimeException("Connection already exists");
        }
        
        User fromUser = userRepository.findById(fromUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        User toUser = userRepository.findById(toUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Connection connection = new Connection();
        connection.setFromUser(fromUser);
        connection.setToUser(toUser);
        connection.setStatus(Connection.ConnectionStatus.PENDING);
        
        Connection savedConnection = connectionRepository.save(connection);
        
        // Log activity
        logActivity(fromUser, ActivityLog.ActivityType.CONNECTION_REQUESTED, 
                   "Sent connection request to " + toUser.getFirstName() + " " + toUser.getLastName(),
                   "CONNECTION", savedConnection.getId());
        
        return savedConnection;
    }
    
    @Transactional
    @CacheEvict(value = {"userConnections", "userFeeds"}, allEntries = true)
    public Connection acceptConnection(Long connectionId, Long userId) {
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new RuntimeException("Connection not found"));
        
        if (!connection.getToUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized to accept this connection");
        }
        
        connection.setStatus(Connection.ConnectionStatus.ACCEPTED);
        Connection savedConnection = connectionRepository.save(connection);
        
        // Log activity
        logActivity(connection.getToUser(), ActivityLog.ActivityType.CONNECTION_ACCEPTED, 
                   "Accepted connection request from " + connection.getFromUser().getFirstName(),
                   "CONNECTION", savedConnection.getId());
        
        return savedConnection;
    }
    
    @Transactional
    @CacheEvict(value = {"userConnections", "userFeeds"}, allEntries = true)
    public void rejectConnection(Long connectionId, Long userId) {
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new RuntimeException("Connection not found"));
        
        if (!connection.getToUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized to reject this connection");
        }
        
        connection.setStatus(Connection.ConnectionStatus.REJECTED);
        connectionRepository.save(connection);
    }
    
    public List<Long> getConnectedUserIds(Long userId) {
        return connectionRepository.findConnectedUserIds(userId);
    }
    
    public List<Connection> getPendingConnections(Long userId) {
        return connectionRepository.findByToUserIdAndStatus(userId, Connection.ConnectionStatus.PENDING);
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

