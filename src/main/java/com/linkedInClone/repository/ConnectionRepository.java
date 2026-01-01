package com.linkedInClone.repository;

import com.linkedInClone.model.Connection;
import com.linkedInClone.model.Connection.ConnectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConnectionRepository extends JpaRepository<Connection, Long> {
    Optional<Connection> findByFromUserIdAndToUserId(Long fromUserId, Long toUserId);
    
    List<Connection> findByFromUserIdAndStatus(Long fromUserId, ConnectionStatus status);
    
    List<Connection> findByToUserIdAndStatus(Long toUserId, ConnectionStatus status);
    
    @Query("SELECT c FROM Connection c WHERE (c.fromUser.id = :userId OR c.toUser.id = :userId) AND c.status = :status")
    List<Connection> findConnectionsByUserIdAndStatus(@Param("userId") Long userId, @Param("status") ConnectionStatus status);
    
    @Query("SELECT DISTINCT CASE WHEN c.fromUser.id = :userId THEN c.toUser.id ELSE c.fromUser.id END FROM Connection c WHERE (c.fromUser.id = :userId OR c.toUser.id = :userId) AND c.status = 'ACCEPTED'")
    List<Long> findConnectedUserIds(@Param("userId") Long userId);
}

