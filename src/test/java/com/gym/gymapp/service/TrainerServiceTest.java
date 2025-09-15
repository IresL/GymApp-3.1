package com.gym.gymapp.service;

import com.gym.gymapp.exception.NotFoundException;
import com.gym.gymapp.model.Trainer;
import com.gym.gymapp.model.TrainingType;
import com.gym.gymapp.model.User;
import com.gym.gymapp.repository.TrainerRepository;
import com.gym.gymapp.repository.TrainingTypeRepository;
import com.gym.gymapp.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock TrainerRepository trainerRepository;
    @Mock TrainingTypeRepository trainingTypeRepository;
    @Mock UserRepository userRepository;
    @Mock UserService userService;
    @Mock AuthService authService;

    @InjectMocks TrainerService trainerService;

    @Test
    void create_ok() {
        // specialization მოიძებნა
        TrainingType type = new TrainingType();
        type.setName("Cardio");
        when(trainingTypeRepository.findByNameIgnoreCase("Cardio"))
                .thenReturn(Optional.of(type));

        // userService.createUser -> CreatedUser (სწორია ასე გამოიყენება)
        User u = new User();
        u.setUsername("gio.k");
        UserService.CreatedUser cu = new UserService.CreatedUser(u, "RAW");
        when(userService.createUser("Gio","K", true)).thenReturn(cu);

        // repository.save უნდა დააბრუნოს Trainer (არა CreatedUser!)
        when(trainerRepository.save(Mockito.any(Trainer.class)))
                .thenAnswer(inv -> inv.getArgument(0, Trainer.class));

        Trainer t = trainerService.create("Gio","K", true, "Cardio");

        assertThat(t.getUser()).isNotNull();
        assertThat(t.getUser().getUsername()).isEqualTo("gio.k");
        assertThat(t.getSpecialization().getName()).isEqualTo("Cardio");
    }

    @Test
    void create_throws_whenTypeMissing() {
        when(trainingTypeRepository.findByNameIgnoreCase("X"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.create("a","b", true, "X"))
                .isInstanceOf(NotFoundException.class);
    }
}
