package com.netflix.demo.controller;

import com.netflix.demo.dtos.request.VideoRequest;
import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.dtos.responces.PageResponce;
import com.netflix.demo.dtos.responces.VedioResponce;
import com.netflix.demo.dtos.responces.VideoStatsReponse;
import com.netflix.demo.service.VideoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    @Autowired
    private VideoService videoService;


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin")
    public ResponseEntity<MessageResponce> createVideoByAdmin(@Valid @RequestBody VideoRequest videoRequest){
        return ResponseEntity.ok(videoService.createVideoByAdmin(videoRequest));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public ResponseEntity<PageResponce<VedioResponce>> getAllAdminVideo(
            @RequestParam(defaultValue = "0")int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(required = false)String search
    ){
        return ResponseEntity.ok(videoService.getAllAdminVideos(page,size,search));
    }


   @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/{id}")
    public ResponseEntity<MessageResponce> updateVideoByAdmin(@PathVariable Long id,@Valid @RequestBody VideoRequest videoRequest){
        return ResponseEntity.ok(videoService.upadateVideoByAdmin(id,videoRequest));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<MessageResponce>deleteVideoByAdmin(@PathVariable Long id){
        return ResponseEntity.ok(videoService.deleteVideoByAdmin(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/{id}/publish")
    public ResponseEntity<MessageResponce> toggleVideoPublishStatusByAdmin(
            @PathVariable Long id, @RequestParam boolean value
    ){
        return ResponseEntity.ok(videoService.toggleVideoPublishStatusByAdmin(id,value));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/status")
    public ResponseEntity<VideoStatsReponse>getAdminStatus(){
        return ResponseEntity.ok(videoService.getAdminStatus());
    }

    @GetMapping("/published")
    public ResponseEntity<PageResponce<VedioResponce>>getPublishedVideos(
            @RequestParam(defaultValue = "0")int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(required = false)String search,
            Authentication authentication
    ){
        final var email = authentication.getName();
        PageResponce<VedioResponce> responce=videoService.getPublishedVideo(page,size,search,email);
        return ResponseEntity.ok(responce);

    }


    @GetMapping("/featured")
    public ResponseEntity<List<VedioResponce>> getFeatiredVideos(){
        List<VedioResponce>responces=videoService.getFeaturedVideos();
    return ResponseEntity.ok(responces);
    }











}
