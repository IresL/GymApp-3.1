package com.gym.gymapp.service;

import com.gym.gymapp.model.Trainee;
import com.gym.gymapp.model.Trainer;
import com.gym.gymapp.model.User;
import com.gym.gymapp.repository.TraineeRepository;
import com.gym.gymapp.repository.TrainerRepository;
import com.gym.gymapp.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {

    @Mock TraineeRepository traineeRepository;
    @Mock TrainerRepository trainerRepository;
    @Mock UserRepository userRepository;
    @Mock UserService userService;
    @Mock AuthService authService;

    @InjectMocks TraineeService traineeService;

    @Test
    void create_ok() {
        // userService.createUser -> CreatedUser (ეს სწორია)
        User u = new User();
        u.setUsername("a.b");
        UserService.CreatedUser cu = new UserService.CreatedUser(u, "RAW");
        when(userService.createUser("a","b", true)).thenReturn(cu);

        // Trainee-ს შენახვა უნდა დააბრუნოს Trainee (არა CreatedUser)
        when(traineeRepository.save(Mockito.any(Trainee.class)))
                .thenAnswer(inv -> inv.getArgument(0, Trainee.class));

        Trainee t = traineeService.create("a","b", true,
                LocalDate.of(2000,1,1), "Addr");

        assertThat(t.getUser()).isNotNull();
        assertThat(t.getUser().getUsername()).isEqualTo("a.b");
        assertThat(t.getDateOfBirth()).isEqualTo(LocalDate.of(2000,1,1));
    }

    @Test
    void updateTrainers_ok() {
        Trainee trn = new Trainee();
        trn.setUser(new User());
        trn.getUser().setUsername("trainee1");
        when(traineeRepository.findByUser_UsernameIgnoreCase("trainee1"))
                .thenReturn(Optional.of(trn));

        Trainer trA = new Trainer();
        trA.setUser(new User());
        trA.getUser().setUsername("tA");
        when(trainerRepository.findByUser_UsernameIgnoreCase("tA"))
                .thenReturn(Optional.of(trA));

        when(traineeRepository.save(Mockito.any(Trainee.class)))
                .thenAnswer(inv -> inv.getArgument(0, Trainee.class));

        traineeService.updateTrainers("authU","authP","trainee1", List.of("tA"));

        verify(traineeRepository).save(Mockito.any(Trainee.class));
    }
}
