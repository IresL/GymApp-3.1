package com.gym.gymapp.service;

import com.gym.gymapp.exception.NotFoundException;
import com.gym.gymapp.model.*;
import com.gym.gymapp.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock TrainingRepository trainingRepository;
    @Mock TraineeRepository traineeRepository;
    @Mock TrainerRepository trainerRepository;
    @Mock TrainingTypeRepository trainingTypeRepository;

    @InjectMocks TrainingService trainingService;

    @Test
    void add_ok() {
        Trainee tn = new Trainee(); tn.setUser(new User()); tn.getUser().setUsername("trainee");
        Trainer tr = new Trainer(); tr.setUser(new User()); tr.getUser().setUsername("trainer");
        TrainingType tp = new TrainingType(); tp.setName("Cardio");
        when(traineeRepository.findByUser_UsernameIgnoreCase("trainee")).thenReturn(Optional.of(tn));
        when(trainerRepository.findByUser_UsernameIgnoreCase("trainer")).thenReturn(Optional.of(tr));
        when(trainingTypeRepository.findByNameIgnoreCase("Cardio")).thenReturn(Optional.of(tp));
        when(trainingRepository.save(any(Training.class))).thenAnswer(a->a.getArgument(0));

        Training t = trainingService.add("trainee","trainer","Run","Cardio", LocalDate.now(), 60);
        assertThat(t.getTrainingDuration()).isEqualTo(60);
    }

    @Test
    void add_missingType() {
        Trainee tn = new Trainee(); tn.setUser(new User()); tn.getUser().setUsername("trainee");
        Trainer tr = new Trainer(); tr.setUser(new User()); tr.getUser().setUsername("trainer");
        when(traineeRepository.findByUser_UsernameIgnoreCase("trainee")).thenReturn(Optional.of(tn));
        when(trainerRepository.findByUser_UsernameIgnoreCase("trainer")).thenReturn(Optional.of(tr));
        when(trainingTypeRepository.findByNameIgnoreCase("X")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.add("trainee","trainer","Run","X", LocalDate.now(), 45))
                .isInstanceOf(NotFoundException.class);
    }
}
