package com.netflix.demo.controller;

import com.netflix.demo.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {


    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping("/upload/video")
    public ResponseEntity<Map<String,String>>uploadVideo(@RequestParam("file")MultipartFile file){
       String uuid= fileUploadService.storeVideoFile(file);
       return ResponseEntity.ok(buildUploadResponce(uuid,file));

    }


    @PostMapping("/upload/image")
    public ResponseEntity<Map<String,String>>uploadImage(@RequestParam("file") MultipartFile file){
      String uuid=  fileUploadService.storeImageFile(file);
      return ResponseEntity.ok(buildUploadResponce(uuid,file));

    }

    private Map<String, String> buildUploadResponce(String uuid, MultipartFile file) {
       Map<String,String> responce = new HashMap<>();
        responce.put("uuid",uuid);
        responce.put("filename",file.getOriginalFilename());
        responce.put("size",String.valueOf(file.getSize()));
        return responce;
    }


    @GetMapping("/video/{uuid}")
    public ResponseEntity<Resource> serveVideo(
            @PathVariable String uuid,
            @RequestHeader(value = "Range",required = false) String rangeHeader,
            @RequestHeader(value = "token",required = false)String tokenParam
    ){
        return fileUploadService.sarveVideo(uuid,rangeHeader);

    }

    @GetMapping("/image/{uuid}")
    public ResponseEntity<Resource> serveImage(@PathVariable String uuid){
        return fileUploadService.serveImage(uuid);
    }


}
