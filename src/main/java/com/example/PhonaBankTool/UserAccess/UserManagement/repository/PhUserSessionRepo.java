package com.example.PhonaBankTool.UserAccess.UserManagement.repository;

import com.example.PhonaBankTool.UserAccess.UserManagement.model.PhUserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PhUserSessionRepo extends JpaRepository<PhUserSession, Long> {
    List<PhUserSession> findByUserIdAndActive(String userUserId, boolean active);
    boolean existsByUserIdAndActive(String userId, Boolean active);


    @Modifying
    @Query(value = "UPDATE PH_USER_SESSION " +
            "SET ACTIVE = 0, ENDED_AT = :now " +
            "WHERE ACTIVE = 1 AND EXPIRES_AT < :now", nativeQuery = true)
    int deactivateSessionsExpiredBefore(@Param("now") LocalDateTime now);
}
