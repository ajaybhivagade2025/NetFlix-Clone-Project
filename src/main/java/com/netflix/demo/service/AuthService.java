package com.netflix.demo.service;

import com.netflix.demo.dtos.request.UserRequest;
import com.netflix.demo.dtos.responces.EmailValidationResponce;
import com.netflix.demo.dtos.responces.LoginResponce;
import com.netflix.demo.dtos.responces.MessageResponce;
import jakarta.validation.Valid;

public interface AuthService {

    MessageResponce signup(@Valid UserRequest request);
    LoginResponce login(String email,String password);
    EmailValidationResponce validateEmail(String email);
    MessageResponce verifyEmail(String token);
    MessageResponce resentVerifationEmail( String email);
    MessageResponce forgotPassword(String email);
    MessageResponce resetPassword(String token,String newPassword);
    MessageResponce changePassword(String email,  String currentPassword,  String newPassword);
    LoginResponce currenetUser(String email);
}

