package com.gym.gymapp.controller;
import java.time.LocalDate;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.any;
import com.gym.gymapp.facade.GymFacade;
import com.gym.gymapp.model.Training;
import com.gym.gymapp.web.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class TrainingControllerTest {

    @Mock GymFacade facade;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        om.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        MappingJackson2HttpMessageConverter conv = new MappingJackson2HttpMessageConverter(om);

        mvc = MockMvcBuilders.standaloneSetup(new TrainingController(facade))
                .setMessageConverters(conv)
                .build();
    }

    @Test
    void add_ok() throws Exception {
        // GymFacade.addTraining(
        //   String authUser, String authPass,
        //   String traineeUsername, String trainerUsername,
        //   String trainingName, String trainingTypeName,
        //   LocalDate trainingDate, Integer durationMinutes)
        when(facade.addTraining(
                anyString(), anyString(),
                anyString(), anyString(),
                anyString(), anyString(),
                any(java.time.LocalDate.class), anyInt()
        )).thenReturn(new com.gym.gymapp.model.Training());

        String body = """
    {
      "traineeUsername": "t1",
      "trainerUsername": "r1",
      "trainingName": "Run",
      "trainingTypeName": "Cardio",
      "trainingDate": "2024-01-01",
      "durationMinutes": 40
    }
    """;

        mvc.perform(post("/api/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .param("authUser", "admin")
                        .param("authPass", "pass"))
                .andExpect(status().isOk());
    }
}
