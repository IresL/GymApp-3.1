package com.gym.gymapp.controller;
import java.time.LocalDate;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.any;
import com.gym.gymapp.dto.RegistrationDtos;
import com.gym.gymapp.facade.GymFacade;
import com.gym.gymapp.model.Trainee;
import com.gym.gymapp.model.User;
import com.gym.gymapp.service.UserService;
import com.gym.gymapp.web.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TraineeControllerTest {

    @Mock GymFacade facade;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mvc = MockMvcBuilders.standaloneSetup(new TraineeController(facade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void register_ok() throws Exception {
        User u = new User();
        u.setUsername("u1");

        var created = new UserService.CreatedUser(u, "RAW");
        when(facade.createTraineeProfile(
                anyString(), anyString(),
                anyBoolean(),
                any(java.time.LocalDate.class),
                anyString()
        )).thenReturn(new UserService.CreatedUser(new User(), "RAW"));

        String body = """
    {
      "firstName": "A",
      "lastName": "B",
      "isActive": true,
      "dateOfBirth": "2000-01-01",
      "address": "Addr"
    }
    """;

        mvc.perform(post("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }
}
