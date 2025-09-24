package com.gym.gymapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gym.gymapp.dto.RegistrationDtos;
import com.gym.gymapp.facade.GymFacade;
import com.gym.gymapp.model.Training;
import com.gym.gymapp.web.GlobalExceptionHandler;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDate;

import static org.hamcrest.Matchers.matchesRegex;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    private MockMvc mvc;

    // mocked facade
    @org.mockito.Mock
    private GymFacade facade;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // ObjectMapper with JavaTime (LocalDate)
        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        om.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        MappingJackson2HttpMessageConverter conv = new MappingJackson2HttpMessageConverter(om);

        // Validator without jakarta.el
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setMessageInterpolator(new ParameterMessageInterpolator());
        validator.afterPropertiesSet();

        this.mvc = MockMvcBuilders
                .standaloneSetup(new TrainingController(facade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(conv)
                .setValidator(validator)
                .build();
    }

    @Test
    void add_ok() throws Exception {
        // stub facade response
        Training created = org.mockito.Mockito.mock(Training.class);
        when(created.getId()).thenReturn(1L);

        when(facade.addTraining(
                anyString(), anyString(),                     // auth headers
                anyString(), anyString(),                     // traineeUsername, trainerUsername
                anyString(), anyString(),                     // trainingName, trainingTypeName
                any(LocalDate.class), anyInt()                // trainingDate, durationMinutes
        )).thenReturn(created);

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
                        .header("X-Auth-User", "admin")
                        .header("X-Auth-Pass", "pass"))
                .andExpect(status().isCreated()) // 201
                .andExpect(header().string("Location", matchesRegex("/api/trainings/\\d+")));
    }
}
