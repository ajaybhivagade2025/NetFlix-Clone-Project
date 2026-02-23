package com.netflix.demo.service.impl;

import com.netflix.demo.dtos.request.UserRequest;
import com.netflix.demo.dtos.responces.EmailValidationResponce;
import com.netflix.demo.dtos.responces.LoginResponce;
import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.entity.User;
import com.netflix.demo.enums.Role;
import com.netflix.demo.exeception.*;
import com.netflix.demo.repo.UserRepository;
import com.netflix.demo.security.JwtUtitl;
import com.netflix.demo.service.AuthService;
import com.netflix.demo.service.EmailService;
import com.netflix.demo.util.ServiceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private EmailService emailService;

  @Autowired
  private JwtUtitl jwtUtitl;

  @Autowired
  private ServiceUtil serviceUtil;

    @Override
    public MessageResponce signup(UserRequest request) {
        if(userRepository.existsByEmail(request.getEmail())){
            throw new EmailAlreadyExistsExeception("Email already exists !!");
        }
        User user=new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(Role.USER);
        user.setActive(true);
        user.setEmailVerified(false);
        String verificationToken= UUID.randomUUID().toString();
        user.setVerificationToken(verificationToken);
        user.setPasswordRestTokenExpiry(Instant.now().plusSeconds(86400));
        userRepository.save(user);
        emailService.sendVerificationEmail(request.getEmail(),verificationToken);
        return new MessageResponce("Registration successful ! Please check your email to verify your account");
    }

    @Override
    public LoginResponce login(String email, String password) {
      User user= userRepository.findByEmail(email)
               .filter(u-> passwordEncoder.matches(password, u.getPassword()))
              .orElseThrow(()->new BadCredentionalExeception("Invalid email or password ."));
              if(!user.isActive()){
                  throw new AccountDeactivedExeception("Your account has been deactivated. please contact support for assistance .. ");
              }
              if (!user.isEmailVerified()){
                  throw new EmailNotVerfiedExeception("Please verify your email address before login in... check your inbox for the verification link ..  ");
              }
              final  String token=jwtUtitl.generateToken(user.getEmail(),user.getRole().name());
         return new LoginResponce(token,user.getEmail(),user.getFullName(),user.getRole().name());
    }

    @Override
    public EmailValidationResponce validateEmail(String email) {
      boolean exists=userRepository.existsByEmail(email);
      return new EmailValidationResponce(exists,!exists);
    }

    @Override
    public MessageResponce verifyEmail(String token) {
User user=userRepository.findByVerificationToken(token).orElseThrow(()->new  InvalidTokenExeception("Invalid or expired verificationToken"));

if (user.getVerificationToken()==null|| user.getPasswordRestTokenExpiry().isBefore(Instant.now())){
    throw new InvalidTokenExeception("Verification link has expired. Please request a new one");
}
user.setEmailVerified(true);
user.setVerificationToken(null);
user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));
        userRepository.save(user);
        return new MessageResponce("Email verified sucessfully ! you can login ");
    }

    @Override
    public MessageResponce resentVerifationEmail(String email) {

        final var user = serviceUtil.getUserByEmail(email);

        final var verificationToken = UUID.randomUUID().toString();
        user.setVerificationToken(verificationToken);
        user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));
        userRepository.save(user);
        emailService.sendVerificationEmail(email,verificationToken);
        return new MessageResponce("Verifiaction email resent sucessfully ! please check your inbox..");
    }

    @Override
    public MessageResponce forgotPassword(String email) {
        final var user = serviceUtil.getUserByEmail(email);
        final var resetToken = UUID.randomUUID().toString();
        user.setPasswordResetToken(resetToken);
        user.setPasswordRestTokenExpiry(Instant.now().plusSeconds(3600));
        userRepository.save(user);
        emailService.sendPasswordResetEmail(email,resetToken);
        return new MessageResponce("Password reset email sent successfully ! Please check your indbox.");
    }

    @Override
    public MessageResponce changePassword(String email, String currentPassword, String newPassword) {
        final var user = serviceUtil.getUserByEmail(email);

        if(!passwordEncoder.matches(currentPassword, user.getPassword())){
            throw new InvalidCredentialExcepiton("Current password is incorrect ");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user)
        ;return new MessageResponce("Password change successfully !");
    }

    @Override
    public LoginResponce currenetUser(String email) {
        final var user = serviceUtil.getUserByEmail(email);
        return new LoginResponce(null,user.getEmail(),user.getFullName(),user.getRole().name());



    }

    public MessageResponce resetPassword(String token,String newPassword){
        final var user = userRepository.findByPasswordResetToken(token)
                .orElseThrow(() -> new InvalidTokenExeception("Invalid or expired reset token"));

        if(user.getPasswordRestTokenExpiry()==null || user.getPasswordRestTokenExpiry().isBefore(Instant.now())){
            throw new InvalidTokenExeception("Reset token has expired ");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordRestTokenExpiry(null);
        userRepository.save(user);
       return new MessageResponce("Password reset successfully, you can now log in with your new password ");
    }


}
