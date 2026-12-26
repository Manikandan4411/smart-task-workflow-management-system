package com.manikandan.taskmanagement.security;

import com.manikandan.taskmanagement.entity.User;
import com.manikandan.taskmanagement.repository.UserRepository;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication is required"
            );
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Authenticated user not found"
                        )
                );

        if (!user.isActive()) {

            throw new AuthenticationCredentialsNotFoundException(
                    "User account is inactive"
            );
        }

        return user;
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public boolean isAdmin() {
        return getCurrentUser().getRole()
                == com.manikandan.taskmanagement.enums.Role.ADMIN;
    }

    public boolean isManager() {
        return getCurrentUser().getRole()
                == com.manikandan.taskmanagement.enums.Role.MANAGER;
    }

    public boolean isTeamMember() {
        return getCurrentUser().getRole()
                == com.manikandan.taskmanagement.enums.Role.TEAM_MEMBER;
    }
}