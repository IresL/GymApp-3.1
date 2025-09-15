package com.gym.gymapp.facade;

import com.gym.gymapp.service.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;

import static org.mockito.Mockito.*;

class GymFacadeTest {

    @Test
    void addTraining_delegates() {
        var auth = Mockito.mock(AuthService.class);
        var usr  = Mockito.mock(UserService.class);
        var trn  = Mockito.mock(TraineeService.class);
        var trr  = Mockito.mock(TrainerService.class);
        var trg  = Mockito.mock(TrainingService.class);

        GymFacade f = new GymFacade(auth, usr, trn, trr, trg);
        f.addTraining("u","p","t1","r1","Run","Cardio", LocalDate.now(), 20);

        // TrainingService.add(...) იღებს 6 არგუმენტს (usernames, name, typeName, date, duration)
        verify(trg).add(any(), any(), any(), any(), any(), any());
    }
}
