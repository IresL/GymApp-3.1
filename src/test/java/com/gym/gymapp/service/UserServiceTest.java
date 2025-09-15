package com.gym.gymapp.service;

import com.gym.gymapp.exception.ValidationException;
import com.gym.gymapp.model.User;
import com.gym.gymapp.repository.UserRepository;
import com.gym.gymapp.util.PasswordGenerator;
import com.gym.gymapp.util.PasswordHasher;
import com.gym.gymapp.util.UsernameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock UsernameGenerator usernameGenerator;
    @Mock PasswordGenerator passwordGenerator;
    @Mock PasswordHasher passwordHasher;

    @InjectMocks UserService userService;

    @Test
    void createUser_ok() {
        when(usernameGenerator.generate("Gio","Kvernadze")).thenReturn("gio.kvernadze");
        when(passwordGenerator.generate()).thenReturn("RAW123");
        when(passwordHasher.encode("RAW123")).thenReturn("HASH");
        //when(userRepository.existsByUsernameIgnoreCase("gio.kvernadze")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0, User.class));

        UserService.CreatedUser cu = userService.createUser("Gio","Kvernadze", true);

        assertThat(cu.user().getUsername()).isEqualTo("gio.kvernadze");
        assertThat(cu.user().getIsActive()).isTrue();
        assertThat(cu.rawPassword()).isEqualTo("RAW123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void changePassword_ok() {
        User u = new User();
        u.setUsername("u1");
        u.setPasswordHash("OLD_HASH");

        when(userRepository.findByUsernameIgnoreCase("u1")).thenReturn(java.util.Optional.of(u));
        when(passwordHasher.matches("old","OLD_HASH")).thenReturn(true);
        when(passwordHasher.encode("new")).thenReturn("NEW_HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0, User.class));

        userService.changePassword("u1","old","new");

        assertThat(u.getPasswordHash()).isEqualTo("NEW_HASH");
        verify(userRepository).save(u);
    }

    @Test
    void changePassword_badOld() {
        User u = new User();
        u.setUsername("u1");
        u.setPasswordHash("OLD_HASH");

        when(userRepository.findByUsernameIgnoreCase("u1")).thenReturn(java.util.Optional.of(u));
        when(passwordHasher.matches("bad","OLD_HASH")).thenReturn(false);

        assertThatThrownBy(() -> userService.changePassword("u1","bad","new"))
                .isInstanceOf(ValidationException.class);
    }
}
