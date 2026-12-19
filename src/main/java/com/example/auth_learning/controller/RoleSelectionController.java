package com.example.auth_learning.controller;

import com.example.auth_learning.entity.Role;
import com.example.auth_learning.entity.User;
import com.example.auth_learning.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class RoleSelectionController {

    private final UserRepository userRepository;

    @PostMapping("/signup/select-role")
    @Transactional
    public String selectRole(
            @RequestParam Role role,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response
    ) {

        if (role != Role.CLIENT && role != Role.EDITOR) {
            throw new IllegalArgumentException("Invalid role");
        }

        OAuth2AuthenticationToken oauth =
                (OAuth2AuthenticationToken) authentication;

        OidcUser principal = (OidcUser) oauth.getPrincipal();

        User user = userRepository
                .findByGoogleId(principal.getSubject())
                .orElseThrow();

        if (user.isRegistrationComplete()) {
            return "redirect:/dashboard";
        }

        user.setRole(role);
        user.setRegistrationComplete(true);
        userRepository.saveAndFlush(user);

        // Refresh Spring Security authorities
        List<GrantedAuthority> authorities =
                new ArrayList<>();

        principal.getAuthorities().stream()
                .filter(a -> !a.getAuthority().startsWith("ROLE_"))
                .forEach(authorities::add);

        authorities.add(
                new SimpleGrantedAuthority("ROLE_" + role.name())
        );

        OidcUser updatedPrincipal = new DefaultOidcUser(
                authorities,
                principal.getIdToken(),
                principal.getUserInfo()
        );

        OAuth2AuthenticationToken updatedAuth =
                new OAuth2AuthenticationToken(
                        updatedPrincipal,
                        authorities,
                        oauth.getAuthorizedClientRegistrationId()
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(updatedAuth);
        SecurityContextHolder.setContext(context);

        new HttpSessionSecurityContextRepository()
                .saveContext(context, request, response);

        return "redirect:/dashboard";
    }
}