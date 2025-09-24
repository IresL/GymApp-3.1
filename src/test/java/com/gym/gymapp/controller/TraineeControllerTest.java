package com.gym.gymapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gym.gymapp.facade.GymFacade;
import com.gym.gymapp.model.User;
import com.gym.gymapp.service.UserService;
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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    private MockMvc mvc;

    @org.mockito.Mock
    private GymFacade facade;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // JSON mapper (LocalDate)
        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        om.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        MappingJackson2HttpMessageConverter conv = new MappingJackson2HttpMessageConverter(om);

        // Validator without jakarta.el
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setMessageInterpolator(new ParameterMessageInterpolator());
        validator.afterPropertiesSet();

        this.mvc = MockMvcBuilders
                .standaloneSetup(new TraineeController(facade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(conv)
                .setValidator(validator)
                .build();
    }

    @Test
    void register_ok() throws Exception {
        // mock CreatedUser (avoid ctor signature coupling)
        UserService.CreatedUser created = org.mockito.Mockito.mock(UserService.CreatedUser.class);
        User user = org.mockito.Mockito.mock(User.class);
        when(user.getUsername()).thenReturn("u1");
        when(created.user()).thenReturn(user);
        when(created.rawPassword()).thenReturn("RAW123!");

        when(facade.createTraineeProfile(
                anyString(), anyString(), anyBoolean(), any(), anyString()
        )).thenReturn(created);

        String body = """
        {
          "firstName": "Ann",
          "lastName": "Lee",
          "dateOfBirth": "2000-01-01",
          "address": "Tbilisi",
          "isActive": true
        }
        """;

        mvc.perform(post("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("X-Auth-User", "admin")
                        .header("X-Auth-Pass", "pass"))
                .andExpect(status().isCreated()) // 201
                .andExpect(header().string("Location", containsString("/api/trainees/u1")))
                .andExpect(jsonPath("$.username", is("u1")))
                .andExpect(jsonPath("$.firstTimePassword", is("RAW123!")));
    }
}
