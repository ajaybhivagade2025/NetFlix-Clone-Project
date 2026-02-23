package com.netflix.demo.service;

import com.netflix.demo.dtos.request.UserRequest;
import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.dtos.responces.PageResponce;
import com.netflix.demo.dtos.responces.UserResponce;

public interface UserService {


    MessageResponce createUser(UserRequest userRequest);
    MessageResponce updateUser(Long id,UserRequest userRequest);

    PageResponce<UserResponce> getUser(int page, int size, String search);

    MessageResponce deleteUser(Long id, String currentUserEmail);

    MessageResponce toggleUserStatud(Long id, String currentUserEmail);


    MessageResponce chanageUserRole(Long id, UserRequest userRequest);
}
