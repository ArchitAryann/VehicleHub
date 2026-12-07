package com.vehiclehub.service;

import com.vehiclehub.config.CustomUserDetails;
import com.vehiclehub.dto.auth.AuthUserResponse;
import com.vehiclehub.dto.auth.LoginRequest;
import com.vehiclehub.dto.auth.RegisterRequest;
import com.vehiclehub.dto.auth.SessionStatusResponse;
import com.vehiclehub.exception.ConflictException;
import com.vehiclehub.exception.ForbiddenException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.exception.UnauthorizedException;
import com.vehiclehub.model.User;
import com.vehiclehub.model.enums.Role;
import com.vehiclehub.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final NotificationService notificationService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            NotificationService notificationService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public AuthUserResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone().trim());
        user.setDriverLicenseNumber(request.driverLicenseNumber() != null ? request.driverLicenseNumber().trim() : null);
        user.setAddress(request.address() != null ? request.address().trim() : null);
        user.setRole(Role.CUSTOMER);
        user.setActive(true);

        User saved = userRepository.save(user);
        notificationService.sendRegistration(saved);
        return AuthUserResponse.from(saved);
    }

    public AuthUserResponse login(
            LoginRequest request,
            boolean requireAdmin,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
            );
        } catch (DisabledException ex) {
            throw new ForbiddenException("Your account has been deactivated. Please contact support.");
        }

        CustomUserDetails details = (CustomUserDetails) authentication.getPrincipal();
        if (requireAdmin && details.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Admin privileges are required to sign in here.");
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        User user = userRepository.findById(details.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return AuthUserResponse.from(user);
    }

    public void logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public AuthUserResponse getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new UnauthorizedException("Not authenticated.");
        }
        if (!(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new UnauthorizedException("Invalid session.");
        }
        User user = userRepository.findById(details.getId())
                .orElseThrow(() -> new UnauthorizedException("User account no longer exists."));
        if (!user.isActive()) {
            throw new ForbiddenException("Account is deactivated.");
        }
        return AuthUserResponse.from(user);
    }

    public SessionStatusResponse getSessionStatus() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return new SessionStatusResponse(false, null);
        }
        if (!(auth.getPrincipal() instanceof CustomUserDetails details)) {
            return new SessionStatusResponse(false, null);
        }
        return userRepository.findById(details.getId())
                .filter(User::isActive)
                .map(user -> new SessionStatusResponse(true, AuthUserResponse.from(user)))
                .orElse(new SessionStatusResponse(false, null));
    }
}
