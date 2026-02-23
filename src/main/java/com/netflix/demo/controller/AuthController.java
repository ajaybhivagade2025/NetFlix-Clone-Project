package com.netflix.demo.controller;

import com.netflix.demo.dtos.request.*;
import com.netflix.demo.dtos.responces.EmailValidationResponce;
import com.netflix.demo.dtos.responces.LoginResponce;
import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    //end-point url =  http://localhost:8083/api/auth/

    @Autowired
    private AuthService authService;

   /* public AuthController(AuthService authService) {
        this.authService = authService;
    }*/

    @GetMapping("/test")
    public String test(Authentication authentication) {
        return authentication.getAuthorities().toString();
    }


    @GetMapping
    public String test() {
        return "Test api";
    }

    @PostMapping("/signup")
    public ResponseEntity<MessageResponce> signup(@Valid @RequestBody UserRequest userRequest) {
        return ResponseEntity.ok(authService.signup(userRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponce> login(@Valid @RequestBody LoginRequest loginRequest) {
        final var responce = authService.login(loginRequest.getEmail(), loginRequest.getPassword());
        return ResponseEntity.ok(responce);
    }


    @GetMapping("/validate-email")
    public ResponseEntity<EmailValidationResponce> validationEmail(@RequestParam String email) {
        return ResponseEntity.ok(authService.validateEmail(email));
    }


    @GetMapping("/verify-email")
    public ResponseEntity<MessageResponce> verifyEmail(@RequestParam String token) {
        return ResponseEntity.ok(authService.verifyEmail(token));
    }


    @PostMapping("/resend-verification")
    public ResponseEntity<MessageResponce> resentVerifaication(@Valid @RequestBody EmailRequest request) {
        return ResponseEntity.ok(authService.resentVerifationEmail(request.getEmail()));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponce> forgotPassword(
            @Valid @RequestBody EmailRequest emailRequest) {

        return ResponseEntity.ok(authService.forgotPassword(emailRequest.getEmail()));
    }


    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponce> resetPassword(
            @Valid @RequestBody ResetPasswordRequest resetPasswordRequest
            ){
        return ResponseEntity.ok(authService.resetPassword(resetPasswordRequest.getToken(),resetPasswordRequest.getNewPassword()));
    }

    @PostMapping("change-password")
    public ResponseEntity<?>changePassword(
            Authentication authentication,
            @Valid @RequestBody ChanagePasswordRequest chanagePasswordRequest
            ){
        final var email = authentication.getName();
        return ResponseEntity.ok(authService.changePassword(
                email,chanagePasswordRequest.getCurrentPassword(),
                chanagePasswordRequest.getNewPassword()
        ));

    }

    @GetMapping("/current-user")
    public ResponseEntity<LoginResponce> currentUser(Authentication authentication){
        final var email = authentication.getName();
        return ResponseEntity.ok(authService.currenetUser(email));
    }



}
