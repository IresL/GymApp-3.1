package com.gym.gymapp.controller;

import com.gym.gymapp.dto.RegistrationDtos;
import com.gym.gymapp.facade.GymFacade;
import com.gym.gymapp.service.UserService;
import io.swagger.annotations.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/trainees")
@Api(tags = "Trainees")
public class TraineeController {

    private final GymFacade facade;

    public TraineeController(GymFacade facade) {
        this.facade = facade;
    }

    public static record CreatedUserDto(String username, String firstTimePassword) {}

    @PostMapping
    @ApiOperation("Register trainee (returns username + first-time password)")
    @ApiResponses({
            @ApiResponse(code = 201, message = "Trainee created"),
            @ApiResponse(code = 400, message = "Bad request / validation error"),
            @ApiResponse(code = 401, message = "Unauthorized"),
            @ApiResponse(code = 409, message = "Conflict"),
            @ApiResponse(code = 500, message = "Server error")
    })
    @ApiImplicitParams({
            @ApiImplicitParam(name = "X-Auth-User", value = "Auth username", required = true, paramType = "header", dataTypeClass = String.class),
            @ApiImplicitParam(name = "X-Auth-Pass", value = "Auth password", required = true, paramType = "header", dataTypeClass = String.class)
    })
    public ResponseEntity<CreatedUserDto> register(
            @Valid @RequestBody RegistrationDtos.TraineeRegisterReq req,
            @RequestHeader("X-Auth-User") String authUser,
            @RequestHeader("X-Auth-Pass") String authPass
    ) {
        UserService.CreatedUser created = facade.createTraineeProfile(
                req.firstName,
                req.lastName,
                req.isActive,
                req.dateOfBirth,
                req.address
        );
        CreatedUserDto body = new CreatedUserDto(created.user().getUsername(), created.rawPassword());
        URI location = URI.create("/api/trainees/" + created.user().getUsername());
        return ResponseEntity.created(location).body(body);
    }
}
