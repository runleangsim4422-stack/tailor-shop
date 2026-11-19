package com.leangsim.tailorshop.security;

import com.leangsim.tailorshop.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Primary;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
@Primary
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {

        return userRepository.findByUsername(username)
                .map(user -> {

                    Set<GrantedAuthority> authorities = new LinkedHashSet<>();

                    user.getRoles().forEach(role -> {

                        authorities.add(
                                new SimpleGrantedAuthority(
                                        "ROLE_" + role.getRoleCode()
                                )
                        );

                        role.getPermissions().forEach(permission ->
                                authorities.add(
                                        new SimpleGrantedAuthority(
                                                permission.getCode()
                                        )
                                )
                        );
                    });

                    return new org.springframework.security.core.userdetails.User(
                            user.getUsername(),
                            user.getPassword(),
                            user.isActive(),
                            true,
                            true,
                            true,
                            authorities
                    );

                })
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found")
                );
    }
}