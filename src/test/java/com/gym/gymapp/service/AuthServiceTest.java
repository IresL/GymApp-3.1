package com.gym.gymapp.service;

import com.gym.gymapp.exception.AuthException;
import com.gym.gymapp.model.User;
import com.gym.gymapp.repository.UserRepository;
import com.gym.gymapp.util.PasswordHasher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.gym.gymapp.exception.NotFoundException;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordHasher passwordHasher;

    @Test
    void requireAuth_ok() {
        User u = new User(); u.setUsername("u"); u.setIsActive(true); u.setPasswordHash("H");
        when(userRepository.findByUsernameIgnoreCase("u")).thenReturn(Optional.of(u));
        when(passwordHasher.matches("p","H")).thenReturn(true);
        new AuthService(userRepository, passwordHasher).requireAuth("u","p");
    }

    @Test
    void requireAuth_fail() {
        when(userRepository.findByUsernameIgnoreCase("x")).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() ->
                new AuthService(userRepository, passwordHasher).requireAuth("x","p"))
                .isInstanceOf(NotFoundException.class);
    }
}
