package com.rentvideo.auth;

import com.rentvideo.common.ConflictException;
import com.rentvideo.user.Role;
import com.rentvideo.user.User;
import com.rentvideo.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock AppUserDetailsService userDetailsService;
    @Mock JwtService jwtService;

    @Test
    void registrationDefaultsToCustomerAndHashesPassword() {
        AuthService service = service();
        when(passwordEncoder.encode("strong-pass")).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = service.register(new RegisterRequest(
                " ADA@Example.com ", "strong-pass", " Ada ", " Lovelace ", null));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("bcrypt-hash");
        assertThat(response.email()).isEqualTo("ada@example.com");
        assertThat(response.role()).isEqualTo(Role.CUSTOMER);
    }

    @Test
    void duplicateEmailIsRejected() {
        AuthService service = service();
        when(userRepository.existsByEmailIgnoreCase("ada@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterRequest(
                "ada@example.com", "strong-pass", "Ada", "Lovelace", Role.CUSTOMER)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
    }

    private AuthService service() {
        return new AuthService(userRepository, passwordEncoder, authenticationManager,
                userDetailsService, jwtService);
    }
}
