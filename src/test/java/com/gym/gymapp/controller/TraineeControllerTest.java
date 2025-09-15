package com.gym.gymapp.controller;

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
        var u = new com.gym.gymapp.model.User();
        u.setUsername("u1");
        var created = new com.gym.gymapp.service.UserService.CreatedUser(u, "RAW");
        when(facade.createTraineeProfile(any(), any(), anyBoolean(), any(), any()))
                .thenReturn(created);

        String body = """
    {
      "firstName":"A",
      "lastName":"B",
      "isActive": true,
      "dateOfBirth":"2000-01-01",
      "address":"Addr"
    }
    """;

        mvc.perform(post("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }
}
