package com.leangsim.tailorshop.security;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


class TokenBlacklistServiceTest {


    @Test
    void shouldBlacklistAndRecognizeActiveToken() {

        TokenBlacklistService service =
                new TokenBlacklistService();


        String token =
                "token-1";


        service.blacklist(
                token,
                Instant.now().plusSeconds(60)
        );


        assertTrue(
                service.isBlacklisted(token)
        );
    }


    @Test
    void shouldIgnoreExpiredBlacklistEntry() {

        TokenBlacklistService service =
                new TokenBlacklistService();


        String token =
                "token-2";


        service.blacklist(
                token,
                Instant.now().minusSeconds(1)
        );


        assertFalse(
                service.isBlacklisted(token)
        );
    }


    @Test
    void shouldReturnFalseForUnknownToken() {

        TokenBlacklistService service =
                new TokenBlacklistService();


        assertFalse(
                service.isBlacklisted(
                        "unknown-token"
                )
        );
    }


    @Test
    void shouldNotBlacklistBlankToken() {

        TokenBlacklistService service =
                new TokenBlacklistService();


        service.blacklist(
                "",
                Instant.now().plusSeconds(60)
        );


        assertFalse(
                service.isBlacklisted("")
        );
    }
}