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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    private MockMvc mvc;

    @org.mockito.Mock
    private GymFacade facade;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // JSON mapper (LocalDate support)
        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        om.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        MappingJackson2HttpMessageConverter conv = new MappingJackson2HttpMessageConverter(om);

        // Validator EL-ზე დამოკიდებულების გარეშე
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setMessageInterpolator(new ParameterMessageInterpolator());
        validator.afterPropertiesSet();

        this.mvc = MockMvcBuilders
                .standaloneSetup(new TrainerController(facade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(conv)
                .setValidator(validator)
                .build();
    }

    @Test
    void register_ok() throws Exception {
        // Stub facade.createTrainerProfile(...)
        UserService.CreatedUser created = org.mockito.Mockito.mock(UserService.CreatedUser.class);
        User user = org.mockito.Mockito.mock(User.class);
        when(user.getUsername()).thenReturn("tr1");
        when(created.user()).thenReturn(user);
        when(created.rawPassword()).thenReturn("RAW!234");

        when(facade.createTrainerProfile(
                anyString(),     // firstName
                anyString(),     // lastName
                anyBoolean(),    // isActive
                anyString()      // specializationName
        )).thenReturn(created);

        // სრულფასოვანი JSON (specializationName არის @NotBlank — სავალდებულოა)
        String body = """
        {
          "firstName": "John",
          "lastName": "Doe",
          "isActive": true,
          "specializationName": "Cardio"
        }
        """;

        mvc.perform(post("/api/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("X-Auth-User", "admin")   // ავტორიზაცია ჰედერებში
                        .header("X-Auth-Pass", "pass"))
                .andExpect(status().isCreated())                 // 201, არა 200
                .andExpect(header().string("Location", "/api/trainers/tr1"))
                .andExpect(jsonPath("$.username").value("tr1"))
                .andExpect(jsonPath("$.firstTimePassword").value("RAW!234"));
    }
}
