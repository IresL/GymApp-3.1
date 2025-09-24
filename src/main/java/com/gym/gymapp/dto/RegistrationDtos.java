package com.gym.gymapp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class RegistrationDtos {

    public static class AddTrainingReq {
        @NotBlank public String traineeUsername;
        @NotBlank public String trainerUsername;
        @NotBlank public String trainingName;
        @NotBlank public String trainingTypeName;
        @NotNull
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        public LocalDate trainingDate;
        @NotNull @Min(1)
        public Integer durationMinutes;
    }

    public static class TraineeRegisterReq {
        @NotBlank public String firstName;
        @NotBlank public String lastName;
        public LocalDate dateOfBirth;
        public String address;
        public boolean isActive = true;
    }

    public static class TrainerRegisterReq {
        @NotBlank public String firstName;
        @NotBlank public String lastName;
        public boolean isActive = true;
        @NotBlank public String specializationName;
    }
}
