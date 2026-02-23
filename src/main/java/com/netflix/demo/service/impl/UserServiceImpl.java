package com.netflix.demo.service.impl;

import com.netflix.demo.dtos.request.UserRequest;
import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.dtos.responces.PageResponce;
import com.netflix.demo.dtos.responces.UserResponce;
import com.netflix.demo.entity.User;
import com.netflix.demo.enums.Role;
import com.netflix.demo.exeception.EmailAlreadyExistsExeception;
import com.netflix.demo.exeception.InvalidRoleExeception;
import com.netflix.demo.repo.UserRepository;
import com.netflix.demo.service.EmailService;
import com.netflix.demo.service.UserService;
import com.netflix.demo.util.PaginationUtils;
import com.netflix.demo.util.ServiceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService
{

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ServiceUtil serviceUtil;

    @Autowired
    private EmailService emailService;

    @Override
    public MessageResponce createUser(UserRequest userRequest) {

        if (userRepository.findByEmail(userRequest.getEmail()).isPresent()){
            throw new EmailAlreadyExistsExeception("Email already exists");
        }
        validateRole(userRequest.getRole());
        User user=new User();
        user.setFullName(userRequest.getFullName());
        user.setEmail(userRequest.getEmail());
        user.setPassword(userRequest.getPassword());
        user.setRole(Role.valueOf(userRequest.getRole().toUpperCase()));
        user.setActive(true);
        final var verification = UUID.randomUUID().toString();
        user.setVerificationToken(verification);
        user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));
        userRepository.save(user);
        emailService.sendVerificationEmail(userRequest.getEmail(),verification);
        return new MessageResponce("User created successfully");
    }

    @Override
    public MessageResponce updateUser(Long id, UserRequest userRequest) {
        final var user = serviceUtil.getUserByIdOrThrow(id);
        ensureNotLastActiveAdmin(user);
        validateRole(userRequest.getRole());
        user.setFullName(userRequest.getFullName());
        user.setRole(Role.valueOf(userRequest.getRole().toUpperCase()));
        userRepository.save(user);
        return new MessageResponce("User updated successfully !");
    }



    private void ensureNotLastActiveAdmin(User user) {
    if(user.isActive() && user.getRole()==Role.ADMIN){
      long activeAdminCount=  userRepository.countByRoleAndActive(Role.ADMIN,true);
      if (activeAdminCount<=1){
          throw new RuntimeException("Cannot deactive the last active admin user");
      }
    }

    }

    private void validateRole(String role) {
        if (Arrays.stream(Role.values()).noneMatch(r -> r.name().equalsIgnoreCase(role))) {
            throw new InvalidRoleExeception("Invalid role: " + role);
        }

    }

    @Override
    public PageResponce<UserResponce> getUser(int page, int size, String search) {
       Pageable pageable = PaginationUtils.createPageRequest(page, size, "id");
       Page<User> userPage=null;

       if(search!=null && !search.trim().isEmpty()){
           userRepository.searchUsers(search.trim(),pageable);
       }else {
            userPage = userRepository.findAll(pageable);
       }
       return PaginationUtils.toPageResponce(userPage,UserResponce::fromEntity);



    }

    @Override
    public MessageResponce deleteUser(Long id, String currentUserEmail) {
        User user=serviceUtil.getUserByIdOrThrow(id);
        if (user.getEmail().equals(currentUserEmail)){
            throw new RuntimeException("You Cannot delete your own account ");
        }
        ensureNotLastActiveAdmin(user,"delete");
        userRepository.deleteById(id);
        return new MessageResponce("User deleted successfully..");
    }

    private void ensureNotLastActiveAdmin(User user,String operation){
        if (user.getRole()==Role.ADMIN){
           long adminCount= userRepository.countByRole(Role.ADMIN);
           if (adminCount<=1){
               throw new RuntimeException("Cannot : "+ operation +"the last admin user");
           }
        }

    }

    @Override
    public MessageResponce toggleUserStatud(Long id, String currentUserEmail) {

        User user=serviceUtil.getUserByIdOrThrow(id);
        if (user.getEmail().equals(currentUserEmail)){
            throw new RuntimeException("You cant deactivate your own account.");
        }
        ensureNotLastActiveAdmin(user);
        user.setActive(!user.isActive());
      userRepository.save(user);
      return new MessageResponce("User status updated successfully..");
    }

    @Override
    public MessageResponce chanageUserRole(Long id, UserRequest userRequest) {
       User user=serviceUtil.getUserByIdOrThrow(id);
       validateRole(userRequest.getRole());

        final var newRole = Role.valueOf(userRequest.getRole().toUpperCase());
        if (user.getRole()==Role.ADMIN && newRole==Role.USER){
            ensureNotLastActiveAdmin(user,"change the role of" );
        }
        user.setRole(newRole);
        userRepository.save(user);
        return new MessageResponce("User role updated successfully...");
    }




}
