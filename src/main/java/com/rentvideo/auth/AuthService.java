package com.rentvideo.auth;

import com.rentvideo.common.ConflictException;
import com.rentvideo.user.Role;
import com.rentvideo.user.User;
import com.rentvideo.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final AppUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, AppUserDetailsService userDetailsService,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        Role role = request.role() == null ? Role.CUSTOMER : request.role();
        User user = userRepository.save(new User(email, passwordEncoder.encode(request.password()),
                request.firstName().trim(), request.lastName().trim(), role));
        return toResponse(user);
    }

    public AuthResponse login(String authorizationHeader) {
        Credentials credentials = decodeBasicAuth(authorizationHeader);
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                credentials.email(), credentials.password()));
        UserDetails details = userDetailsService.loadUserByUsername(credentials.email());
        User user = userRepository.findByEmailIgnoreCase(credentials.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        return new AuthResponse(jwtService.generateToken(details), "Bearer",
                jwtService.getExpirationMillis() / 1000, user.getEmail(), user.getRole());
    }

    private Credentials decodeBasicAuth(String header) {
        if (header == null || !header.regionMatches(true, 0, "Basic ", 0, 6)) {
            throw new BadCredentialsException("Basic authentication is required");
        }
        try {
            String decoded = new String(Base64.getDecoder().decode(header.substring(6)), StandardCharsets.UTF_8);
            int separator = decoded.indexOf(':');
            if (separator <= 0) {
                throw new BadCredentialsException("Malformed Basic credentials");
            }
            return new Credentials(decoded.substring(0, separator).trim().toLowerCase(),
                    decoded.substring(separator + 1));
        } catch (IllegalArgumentException ex) {
            throw new BadCredentialsException("Malformed Basic credentials", ex);
        }
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole());
    }

    private record Credentials(String email, String password) { }
}
