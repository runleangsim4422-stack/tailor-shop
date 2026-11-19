package com.leangsim.tailorshop.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {

    /**
     * Store:
     *
     * JWT Token
     *      ↓
     * Expiration Time
     */
    private final Map<String, Instant> blacklistedTokens =
            new ConcurrentHashMap<>();


    /**
     * Add token to blacklist.
     */
    public void blacklist(
            String token,
            Instant expiresAt
    ) {

        if (token == null || token.isBlank()) {
            return;
        }

        if (expiresAt == null) {
            return;
        }

        /*
         * If token is already expired,
         * there is no reason to store it.
         */
        if (expiresAt.isBefore(Instant.now())) {
            return;
        }

        blacklistedTokens.put(
                token,
                expiresAt
        );
    }


    /**
     * Check whether token has been revoked.
     */
    public boolean isBlacklisted(
            String token
    ) {

        if (token == null || token.isBlank()) {
            return false;
        }

        Instant expiresAt =
                blacklistedTokens.get(token);

        /*
         * Token has never been blacklisted.
         */
        if (expiresAt == null) {
            return false;
        }

        /*
         * Remove expired blacklist record.
         */
        if (expiresAt.isBefore(Instant.now())) {

            blacklistedTokens.remove(token);

            return false;
        }

        return true;
    }


    /**
     * Remove expired tokens manually.
     *
     * This can be called by scheduled cleanup
     * if needed in the future.
     */
    public void removeExpiredTokens() {

        Instant now = Instant.now();

        blacklistedTokens
                .entrySet()
                .removeIf(
                        entry ->
                                entry.getValue()
                                        .isBefore(now)
                );
    }
}