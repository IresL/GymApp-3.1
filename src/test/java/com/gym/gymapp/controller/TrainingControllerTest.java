package com.gym.gymapp.controller;

import com.gym.gymapp.facade.GymFacade;
import com.gym.gymapp.model.Training;
import com.gym.gymapp.web.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TrainingControllerTest {

    @Mock GymFacade facade;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mvc = MockMvcBuilders.standaloneSetup(new TrainingController(facade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void add_ok() throws Exception {
        // დააბრუნე რეალური ობიექტი, არა null
        when(facade.addTraining(
                any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new Training());

        String body = """
        {
          "traineeUsername":"t1",
          "trainerUsername":"r1",
          "trainingName":"Run",
          "trainingTypeName":"Cardio",
          "trainingDate":"2024-01-01",
          "durationMinutes":40
        }
        """;

        mvc.perform(post("/api/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .param("authUser","admin")
                        .param("authPass","pass"))
                .andExpect(status().isOk());
    }
}
