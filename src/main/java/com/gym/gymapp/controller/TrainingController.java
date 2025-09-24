package com.gym.gymapp.controller;

import com.gym.gymapp.dto.RegistrationDtos;
import com.gym.gymapp.facade.GymFacade;
import com.gym.gymapp.model.Training;
import io.swagger.annotations.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/trainings")
@Api(tags = "Trainings")
public class TrainingController {

    private final GymFacade facade;

    public TrainingController(GymFacade facade) {
        this.facade = facade;
    }

    @PostMapping
    @ApiOperation("Add training")
    @ApiResponses({
            @ApiResponse(code = 201, message = "Training created"),
            @ApiResponse(code = 400, message = "Bad request / validation error"),
            @ApiResponse(code = 401, message = "Unauthorized"),
            @ApiResponse(code = 404, message = "Related entity not found"),
            @ApiResponse(code = 409, message = "Conflict"),
            @ApiResponse(code = 500, message = "Server error")
    })
    @ApiImplicitParams({
            @ApiImplicitParam(name = "X-Auth-User", value = "Auth username", required = true, paramType = "header", dataTypeClass = String.class),
            @ApiImplicitParam(name = "X-Auth-Pass", value = "Auth password", required = true, paramType = "header", dataTypeClass = String.class)
    })
    public ResponseEntity<Void> add(
            @Valid @RequestBody RegistrationDtos.AddTrainingReq req,
            @RequestHeader("X-Auth-User") String authUser,
            @RequestHeader("X-Auth-Pass") String authPass
    ) {
        Training created = facade.addTraining(
                authUser, authPass,
                req.traineeUsername,
                req.trainerUsername,
                req.trainingName,
                req.trainingTypeName,
                req.trainingDate,
                req.durationMinutes
        );
        URI location = URI.create("/api/trainings/" + created.getId());
        return ResponseEntity.created(location).build();
    }
}
