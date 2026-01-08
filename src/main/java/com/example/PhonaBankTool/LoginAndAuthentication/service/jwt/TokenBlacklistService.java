package com.example.PhonaBankTool.LoginAndAuthentication.service.jwt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {

    private static final Logger log = LoggerFactory.getLogger(TokenBlacklistService.class);

    private final Map<String, Date> blacklist = new ConcurrentHashMap<>();

    public void addToBlacklist(String token, Date expirationDate) {
        blacklist.put(token, expirationDate);
        log.debug("Token added to blacklist. Current size: {}", blacklist.size());
    }

    public boolean isBlacklisted(String token) {
        return blacklist.containsKey(token);
    }

    @Scheduled(fixedRate = 3600000) // Run every hour
    public void cleanupExpiredTokens() {
        Date now = new Date();
        int sizeBefore = blacklist.size();

        blacklist.entrySet().removeIf(entry -> entry.getValue().before(now));

        int sizeAfter = blacklist.size();
        if (sizeBefore > sizeAfter) {
            log.info("Cleaned up {} expired tokens from blacklist. Remaining: {}",
                    sizeBefore - sizeAfter, sizeAfter);
        }
    }

    public int getBlacklistSize() {
        return blacklist.size();
    }

    public void clearBlacklist() {
        int size = blacklist.size();
        blacklist.clear();
        log.warn("Blacklist cleared. {} tokens removed.", size);
    }
}