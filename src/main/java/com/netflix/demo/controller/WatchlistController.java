package com.netflix.demo.controller;

import com.netflix.demo.dtos.responces.MessageResponce;
import com.netflix.demo.dtos.responces.PageResponce;
import com.netflix.demo.dtos.responces.VedioResponce;
import com.netflix.demo.service.WatchlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {

    @Autowired
    private WatchlistService watchlistService;


            @PostMapping("/{videoId}")
    public ResponseEntity<MessageResponce> addToWatchlist(@PathVariable Long videoId, Authentication authentication){
                final var email = authentication.getName();
                return ResponseEntity.ok(watchlistService.addToWatchlist(videoId,email));

            }


            @DeleteMapping("/{videoId}")
    public ResponseEntity<MessageResponce>removeFromWatchlist(
            @PathVariable Long videoId,Authentication authentication
            ){
                final var email = authentication.getName();
                return ResponseEntity.ok(watchlistService.removeFromWatchlist(email,videoId));
            }


            @GetMapping
    public ResponseEntity<PageResponce<VedioResponce>> getWatchlist(
            @RequestParam(defaultValue = "0")int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(required = false)String search,
            Authentication authentication
            ){
                String email=authentication.getName();
               PageResponce<VedioResponce>responce= watchlistService.getWatchlistPagination(email,page,size,search);
               return ResponseEntity.ok(responce);
            }







}

