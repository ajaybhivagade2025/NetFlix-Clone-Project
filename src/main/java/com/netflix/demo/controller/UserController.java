package com.netflix.demo.controller;

import com.netflix.demo.dtos.request.UserRequest;
import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.dtos.responces.PageResponce;
import com.netflix.demo.dtos.responces.UserResponce;
import com.netflix.demo.service.UserService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<MessageResponce> createUser(@RequestBody UserRequest userRequest){
        return ResponseEntity.ok(userService.createUser(userRequest));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MessageResponce> updateUser(@PathVariable Long id,@RequestBody UserRequest userRequest){
        return ResponseEntity.ok(userService.updateUser(id,userRequest));
    }

    @GetMapping
    public ResponseEntity<PageResponce<UserResponce>> getAllUser(
            @RequestParam(defaultValue = "0")int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(required = false)String search)
    {
        return ResponseEntity.ok(userService.getUser(page,size,search));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponce> deleteUser(@PathVariable Long id, Authentication authentication){
        final var currentUserEmail = authentication.getName();
        return ResponseEntity.ok(userService.deleteUser(id,currentUserEmail));

    }


    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<MessageResponce> toggleUserStatus(
            @PathVariable Long id,Authentication authentication
    ){
        final var currentUserEmail = authentication.getName();
        return ResponseEntity.ok(userService.toggleUserStatud(id,currentUserEmail));
    }

    @PutMapping("/{id}/change-role")
    public ResponseEntity<MessageResponce> changeUserRole(
            @PathVariable Long id, @RequestBody UserRequest userRequest
    ){
        return  ResponseEntity.ok(userService.chanageUserRole(id,userRequest));
    }



}
