package com.leangsim.tailorshop.security;

import com.leangsim.tailorshop.entity.Role;
import com.leangsim.tailorshop.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-expiration}")
    private Long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private Long refreshTokenExpiration;


    // =========================================================
    // ACCESS TOKEN
    // =========================================================

    public String generateAccessToken(User user) {

        Map<String, Object> claims =
                buildUserClaims(user);

        claims.put("tokenType", "ACCESS");

        return generateToken(
                claims,
                user.getUsername(),
                accessTokenExpiration
        );
    }


    // =========================================================
    // REFRESH TOKEN
    // =========================================================

    public String generateRefreshToken(User user) {

        Map<String, Object> claims =
                new HashMap<>();

        claims.put("tokenType", "REFRESH");

        return generateToken(
                claims,
                user.getUsername(),
                refreshTokenExpiration
        );
    }


    // =========================================================
    // GENERATE TOKEN
    // =========================================================

    private String generateToken(
            Map<String, Object> claims,
            String username,
            Long expiration
    ) {

        Date now = new Date();

        Date expiryDate =
                new Date(
                        now.getTime() + expiration
                );

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(
                        getSigningKey(),
                        Jwts.SIG.HS512
                )
                .compact();
    }


    // =========================================================
    // EXTRACT USERNAME
    // =========================================================

    public String extractUsername(String token) {

        return extractClaim(
                token,
                Claims::getSubject
        );
    }


    // =========================================================
    // EXTRACT EXPIRATION
    // =========================================================

    public Date extractExpiration(String token) {

        return extractClaim(
                token,
                Claims::getExpiration
        );
    }


    // =========================================================
    // EXTRACT TOKEN TYPE
    // =========================================================

    public String extractTokenType(String token) {

        return extractClaim(
                token,
                claims -> claims.get("tokenType", String.class)
        );
    }


    // =========================================================
    // GENERIC EXTRACT CLAIM
    // =========================================================

    public <T> T extractClaim(
            String token,
            Function<Claims, T> claimsResolver
    ) {

        Claims claims =
                extractAllClaims(token);

        return claimsResolver.apply(claims);
    }


    // =========================================================
    // VALIDATE ACCESS TOKEN
    // =========================================================

    public boolean isTokenValid(
            String token,
            UserDetails userDetails
    ) {

        try {

            String username =
                    extractUsername(token);

            String tokenType =
                    extractTokenType(token);

            return username != null
                    && username.equals(
                    userDetails.getUsername()
            )
                    && "ACCESS".equals(tokenType)
                    && !isTokenExpired(token);

        } catch (Exception e) {

            log.warn(
                    "Invalid access token: {}",
                    e.getMessage()
            );

            return false;
        }
    }


    // =========================================================
    // VALIDATE TOKEN
    // =========================================================

    public boolean isTokenValid(String token) {

        try {

            extractAllClaims(token);

            return !isTokenExpired(token);

        } catch (Exception e) {

            log.warn(
                    "Invalid JWT token: {}",
                    e.getMessage()
            );

            return false;
        }
    }


    // =========================================================
    // VALIDATE REFRESH TOKEN
    // =========================================================

    public boolean isRefreshTokenValid(
            String token
    ) {

        try {

            String tokenType =
                    extractTokenType(token);

            return "REFRESH".equals(tokenType)
                    && !isTokenExpired(token);

        } catch (Exception e) {

            log.warn(
                    "Invalid refresh token: {}",
                    e.getMessage()
            );

            return false;
        }
    }


    // =========================================================
    // CHECK EXPIRATION
    // =========================================================

    private boolean isTokenExpired(
            String token
    ) {

        Date expiration =
                extractExpiration(token);

        return expiration.before(
                new Date()
        );
    }


    // =========================================================
    // PARSE JWT
    // =========================================================

    private Claims extractAllClaims(
            String token
    ) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }


    // =========================================================
    // USER CLAIMS
    // =========================================================

    private Map<String, Object> buildUserClaims(
            User user
    ) {

        Map<String, Object> claims =
                new HashMap<>();


        claims.put(
                "userId",
                user.getId()
        );


        claims.put(
                "fullName",
                user.getFullName()
        );


        if (
                user.getRoles() != null
                        &&
                        !user.getRoles().isEmpty()
        ) {

            List<String> roles =
                    user.getRoles()
                            .stream()
                            .map(Role::getRoleCode)
                            .collect(
                                    Collectors.toList()
                            );

            claims.put(
                    "roles",
                    roles
            );
        }


        return claims;
    }


    // =========================================================
    // SIGNING KEY
    // =========================================================

    private SecretKey getSigningKey() {

        byte[] keyBytes =
                secret.getBytes(
                        StandardCharsets.UTF_8
                );


        /*
         * HS512 requires at least 64 bytes.
         */
        if (keyBytes.length < 64) {

            throw new IllegalStateException(
                    "JWT secret must be at least 64 bytes for HS512"
            );
        }


        return Keys.hmacShaKeyFor(
                keyBytes
        );
    }
}