package com.gym.gymapp.controller;

import com.gym.gymapp.dto.RegistrationDtos;
import com.gym.gymapp.facade.GymFacade;
import com.gym.gymapp.model.Trainer;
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

class TrainerControllerTest {

    @Mock GymFacade facade;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mvc = MockMvcBuilders.standaloneSetup(new TrainerController(facade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void register_ok() throws Exception {
        User u = new User(); u.setUsername("t1");
        var created = new UserService.CreatedUser(u, "RAW");
        when(facade.createTrainerProfile(any(), any(), anyBoolean(), any())).thenReturn(created);

        String body = """
        {"firstName":"A","lastName":"B","specialization":"Cardio"}
        """;
        mvc.perform(post("/api/trainers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }
}
