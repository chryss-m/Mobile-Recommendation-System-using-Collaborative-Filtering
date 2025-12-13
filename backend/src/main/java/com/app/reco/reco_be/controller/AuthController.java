package com.app.reco.reco_be.controller;

import com.app.reco.reco_be.entity.AppUserEntity;
import com.app.reco.reco_be.service.UserService;
import com.app.reco.reco_be.dto.LoginRequestDto;
import com.app.reco.reco_be.dto.RegisterRequestDto;
import com.app.reco.reco_be.dto.UserDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

//authentication controller for user registration and login
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    //registration endpoint --> expected behavior from UserService.register():
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequestDto request) {
        try {
            //the service layer handles validation and uniqueness checks
            AppUserEntity created = userService.register(request.getUsername(), request.getPassword());

            //201
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(UserDto.fromEntity(created));

        }
        catch (IllegalArgumentException ex) {

            HttpStatus status;

            if ("Username already exists".equals(ex.getMessage())) {
                status = HttpStatus.CONFLICT;  //409
            }
            else if ("Password must be at least 6 characters".equals(ex.getMessage()) || "Username is required".equals(ex.getMessage())) {
                status = HttpStatus.BAD_REQUEST; //400
            }
            else {
                status = HttpStatus.BAD_REQUEST;
            }

            Map<String, String> body = new HashMap<>();
            body.put("error", ex.getMessage());

            return ResponseEntity.status(status).body(body);
        }
    }

    //login endpoint --> expected behavior from UserService.login():
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequestDto request) {
        try {
            AppUserEntity user = userService.login(request.getUsername(), request.getPassword());

            //if successful, return 200 with user info
            return ResponseEntity.ok(UserDto.fromEntity(user));

        }
        catch (IllegalArgumentException ex) {

            HttpStatus status;

            if ("Invalid credentials".equals(ex.getMessage())) {
                status = HttpStatus.UNAUTHORIZED;   //401
            }
            else {
                status = HttpStatus.BAD_REQUEST;    //fallback
            }

            Map<String, String> body = new HashMap<>();
            body.put("error", ex.getMessage());

            return ResponseEntity.status(status).body(body);
        }
    }
}
