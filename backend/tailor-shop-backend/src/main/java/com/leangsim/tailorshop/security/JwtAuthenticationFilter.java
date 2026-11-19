package com.leangsim.tailorshop.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {


    private final JwtService jwtService;

    private final UserDetailsService userDetailsService;

    private final TokenBlacklistService tokenBlacklistService;


    @Override
    protected void doFilterInternal(

            HttpServletRequest request,

            HttpServletResponse response,

            FilterChain filterChain

    ) throws ServletException, IOException {


        /*
         * Get Authorization header.
         */
        final String authHeader =
                request.getHeader("Authorization");


        /*
         * No Authorization header.
         *
         * Continue request.
         */
        if (
                authHeader == null
                        ||
                        !authHeader.startsWith("Bearer ")
        ) {

            filterChain.doFilter(
                    request,
                    response
            );

            return;
        }


        /*
         * Extract JWT.
         */
        final String jwt =
                authHeader
                        .substring(7)
                        .trim();


        /*
         * Empty token.
         */
        if (jwt.isBlank()) {

            sendUnauthorized(
                    response,
                    "Token is missing"
            );

            return;
        }


        /*
         * IMPORTANT:
         *
         * Check blacklist BEFORE
         * validating / authenticating JWT.
         */
        if (
                tokenBlacklistService
                        .isBlacklisted(jwt)
        ) {

            sendUnauthorized(
                    response,
                    "Token has been revoked"
            );

            return;
        }


        try {

            /*
             * Extract username from JWT.
             */
            final String username =
                    jwtService.extractUsername(jwt);


            /*
             * Only authenticate if SecurityContext
             * does not already contain authentication.
             */
            if (
                    username != null
                            &&
                            SecurityContextHolder
                                    .getContext()
                                    .getAuthentication() == null
            ) {


                UserDetails userDetails =
                        userDetailsService
                                .loadUserByUsername(
                                        username
                                );


                /*
                 * Validate:
                 *
                 * 1. Signature
                 * 2. Username
                 * 3. Expiration
                 */
                if (
                        jwtService.isTokenValid(
                                jwt,
                                userDetails
                        )
                ) {


                    UsernamePasswordAuthenticationToken
                            authenticationToken =

                            new UsernamePasswordAuthenticationToken(

                                    userDetails,

                                    null,

                                    userDetails
                                            .getAuthorities()
                            );


                    authenticationToken.setDetails(

                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)

                    );


                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(
                                    authenticationToken
                            );
                }
            }


        } catch (Exception ex) {

            sendUnauthorized(
                    response,
                    "Invalid or expired token"
            );

            return;
        }


        /*
         * Continue request.
         */
        filterChain.doFilter(
                request,
                response
        );
    }


    /**
     * Send 401 response.
     */
    private void sendUnauthorized(

            HttpServletResponse response,

            String message

    ) throws IOException {


        response.setStatus(
                HttpStatus.UNAUTHORIZED.value()
        );

        response.setContentType(
                "application/json"
        );

        response.setCharacterEncoding(
                "UTF-8"
        );


        response.getWriter().write(

                """
                {
                    "status": 401,
                    "message": "%s"
                }
                """.formatted(message)

        );
    }
}