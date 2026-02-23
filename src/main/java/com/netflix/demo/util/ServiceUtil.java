package com.netflix.demo.util;

import com.netflix.demo.entity.User;
import com.netflix.demo.entity.Video;
import com.netflix.demo.exeception.ResourcesNotFoundExeception;
import com.netflix.demo.repo.UserRepository;
import com.netflix.demo.repo.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class ServiceUtil {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VideoRepository videoRepository;

    public User getUserByEmail(String email){
        return userRepository.findByEmail(email)
                .orElseThrow(()->new ResourcesNotFoundExeception("User not found with email: "+email));
    }

    public User getUserByIdOrThrow(Long id){
        return userRepository.findById(id)
                .orElseThrow(()->new ResourcesNotFoundExeception("User not found with id : "+id));
    }

    public Video getVideoByIdOrThrow(Long id){
        return  videoRepository.findById(id)
                .orElseThrow(()->new ResourcesNotFoundExeception("Video not found with id :"+id));
    }


}
