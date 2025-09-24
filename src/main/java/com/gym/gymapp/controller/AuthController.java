package com.gym.gymapp.controller;

import com.gym.gymapp.dto.AuthDtos;
import com.gym.gymapp.facade.GymFacade;
import io.swagger.annotations.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Api(tags = "Auth")
public class AuthController {

    private final GymFacade facade;

    public AuthController(GymFacade facade) {
        this.facade = facade;
    }

    @PatchMapping("/password")
    @ApiOperation("Change password")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "X-Auth-User", value = "Auth username", required = true, paramType = "header", dataTypeClass = String.class),
            @ApiImplicitParam(name = "X-Auth-Pass", value = "Auth password", required = true, paramType = "header", dataTypeClass = String.class)
    })
    @ApiResponses({
            @ApiResponse(code = 204, message = "Password changed"),
            @ApiResponse(code = 400, message = "Bad request / validation error"),
            @ApiResponse(code = 401, message = "Unauthorized")
    })
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody AuthDtos.ChangePasswordReq req,
            @RequestHeader("X-Auth-User") String authUser,
            @RequestHeader("X-Auth-Pass") String authPass
    ) {
        facade.changePassword(authUser, authPass, req.username, req.oldPassword, req.newPassword);
        return ResponseEntity.noContent().build(); // 204
    }
}
