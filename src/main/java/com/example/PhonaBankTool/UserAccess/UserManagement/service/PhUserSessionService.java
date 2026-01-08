package com.example.PhonaBankTool.UserAccess.UserManagement.service;

import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.model.PhUserSession;
import com.example.PhonaBankTool.UserAccess.UserManagement.repository.PhUserSessionRepo;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PhUserSessionService {

    private final PhUserSessionRepo phUserSessionRepo;
    private final Logger log = LoggerFactory.getLogger(PhUserSessionService.class);

    public PhUserSessionService(PhUserSessionRepo phUserSessionRepo) {
        this.phUserSessionRepo = phUserSessionRepo;
    }

    public void deactivateUserSession(String sessionId) {
        try {
            Long parsedSessionId = Long.parseLong(sessionId);
            phUserSessionRepo.findById(parsedSessionId).ifPresent(phUserSession -> {
                phUserSession.setActive(false);
                phUserSession.setEndedAt(LocalDateTime.now());
                phUserSessionRepo.save(phUserSession);
                log.debug("Session deactivated");
            });
        } catch (NumberFormatException e) {
            log.error("Invalid session ID format: {}", sessionId);
            throw new IllegalArgumentException("Invalid session ID");
        }
    }

    public boolean hasActiveSession(String userId) {
        // Use exists query instead of fetching entire list
        return userId!=null && phUserSessionRepo.existsByUserIdAndActive(userId, true);
    }

    public PhUserSession createSessionForUser(UserDTO user) {
        PhUserSession phUserSession = new PhUserSession();
        phUserSession.setUserId(user.getUserId());
        phUserSession.setActive(true);
        phUserSession.setStartedAt(LocalDateTime.now());
        phUserSession.setExpiresAt(LocalDateTime.now().plusHours(8));
        return phUserSessionRepo.save(phUserSession);
    }

    @Transactional
    @Scheduled(cron = "0 0 */8 * * *")
    public void cleanupExpiredSessions() {
        log.info("Deactivating expired session cron job started");
        int deActivated = phUserSessionRepo.deactivateSessionsExpiredBefore(LocalDateTime.now());
        log.info("Deactivated sessions =  {}", deActivated);
    }
}
