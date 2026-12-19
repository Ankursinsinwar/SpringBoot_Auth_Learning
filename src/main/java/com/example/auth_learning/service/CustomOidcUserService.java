package com.example.auth_learning.service;

import com.example.auth_learning.entity.Role;
import com.example.auth_learning.entity.User;
import com.example.auth_learning.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;

import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private final UserRepository userRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest request) {

        // 1. Let Spring Security load the Google user
        OidcUser oidcUser = super.loadUser(request);

        // 2. Extract Google information
        String googleId = oidcUser.getSubject();
        String email = oidcUser.getEmail();
        String name = oidcUser.getFullName();

        // 3. Validate email
        if (email == null || email.isBlank()
                || !Boolean.TRUE.equals(oidcUser.getEmailVerified())) {

            throw new IllegalStateException(
                    "A verified Google email is required");
        }

        // 4. Find existing user or create a new one
        User user = userRepository.findByGoogleId(googleId)
                .orElseGet(() -> {

                    // Prevent linking a different Google identity
                    // to an existing email automatically.
                    if (userRepository.findByEmail(email).isPresent()) {
                        throw new IllegalStateException(
                                "Email already belongs to another account");
                    }

                    User newUser = User.builder()
                            .googleId(googleId)
                            .email(email)
                            .name(name != null ? name : email)
                            .role(Role.CLIENT)
                            .registrationComplete(false)
                            .build();

                    return userRepository.save(newUser);
                });

        // 5. Add our application's role
        List<GrantedAuthority> authorities = new ArrayList<>(
                oidcUser.getAuthorities());

        authorities.add(
                new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()));

        // 6. Return the authenticated Google user
        // with our application's authorities
        return new DefaultOidcUser(
                authorities,
                oidcUser.getIdToken(),
                oidcUser.getUserInfo());
    }
}