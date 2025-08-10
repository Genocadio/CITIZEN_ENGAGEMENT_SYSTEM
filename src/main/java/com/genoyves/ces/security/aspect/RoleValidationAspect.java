package com.genoyves.ces.security.aspect;


import com.genoyves.ces.entity.User;
import com.genoyves.ces.security.annotation.HasRole;
import com.genoyves.ces.service.UserService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@RequiredArgsConstructor
public class RoleValidationAspect {

    private final UserService userService;

    @Before("@annotation(hasRole) || @within(hasRole)")
    public void checkRole(HasRole hasRole) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        String email = authentication.getName();
        User currentUser = userService.getCurrentUser();

        boolean hasRequiredRole = Arrays.stream(hasRole.value())
                .anyMatch(role -> role == currentUser.getRole());

        if (!hasRequiredRole) {
            throw new AccessDeniedException("Insufficient privileges");
        }
    }
}
