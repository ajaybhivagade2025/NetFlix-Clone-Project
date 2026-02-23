package com.netflix.demo.service.impl;

import com.netflix.demo.service.FileUploadService;
import com.netflix.demo.util.FileHandleUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileUploadServiceImpl implements FileUploadService {

    private Path videoStorageLocation;
    private Path imageStorageLocation;

    @Value("${file.upload.video.dir:uploads/videos}")
    private String videoDir;

    @Value("${file.upload.image.dir:uploads/images}")
    private String imageDir;

    @PostConstruct
    public void init() {
        this.videoStorageLocation = Path.of(videoDir).toAbsolutePath().normalize();
        this.imageStorageLocation = Path.of(imageDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.videoStorageLocation);
            Files.createDirectories(this.imageStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the upload files will be stored ..", ex);
        }
    }


    @Override
    public String storeVideoFile(MultipartFile file) {
        return sotreFile(file, videoStorageLocation);
    }

    @Override
    public String storeImageFile(MultipartFile file) {
        return sotreFile(file,imageStorageLocation);
    }

    @Override
    public ResponseEntity<Resource> sarveVideo(String uuid, String rangeHeader) {

        try {
          Path filePath=  FileHandleUtil.findFileByUuid(videoStorageLocation,uuid);
            final var resource = FileHandleUtil.createFullResource(filePath);
            String filename=resource.getFilename();
            String contectType=FileHandleUtil.deactiveContentType(filename);
            final var fileLength =resource.contentLength();
            if (isFullcontentRequest(rangeHeader)){
                return buildFullVudeoResponce(resource,contectType,filename,fileLength);
            }
            return buildPartialVideoResponce(filePath,rangeHeader,contectType,filename,fileLength);


        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }


    }

    @Override
    public ResponseEntity<Resource> serveImage(String uuid) {

        try {
            final var filePath = FileHandleUtil.findFileByUuid(imageStorageLocation, uuid);
            final var resource = FileHandleUtil.createFullResource(filePath);

            final var filename = resource.getFilename();
            final var contentType = FileHandleUtil.detectImageContentType(filename);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .body(resource);
        }catch (Exception ex){
            return ResponseEntity.notFound().build();
        }

    }

    private ResponseEntity<Resource> buildPartialVideoResponce(Path filePath, String rangeHeader, String contectType, String filename, long fileLength) throws IOException {
        long[] range=FileHandleUtil.parseRangeHead(rangeHeader,fileLength);
        long rangStart=range[0];
        long rangeEnd=range[1];

        if(!isValidRange(rangStart,rangeEnd,fileLength)) {
            return bulidRangeNotSatisfiableResponse(fileLength);
        }

      long contentLength = rangeEnd - rangStart + 1;
       Resource rangeResource= FileHandleUtil.createRangeResource(filePath,rangStart,contentLength);

       return ResponseEntity.status(206)
               .contentType(MediaType.parseMediaType(contectType))
               .header(HttpHeaders.CONTENT_DISPOSITION,"inline: filename\""+filename+ "\"")
               .header(HttpHeaders.ACCEPT_RANGES,"bytes")
               .header(
                       HttpHeaders.CONTENT_RANGE,"bytes" + rangStart + "."+rangeEnd + "/"+fileLength)
               .header(HttpHeaders.CONTENT_LENGTH,String.valueOf(contentLength))
               .body(rangeResource);


    }

    private ResponseEntity<Resource> bulidRangeNotSatisfiableResponse(long fileLength) {
return ResponseEntity.status(416)
        .header(HttpHeaders.CONTENT_RANGE,"bytes */"+fileLength)
        .build();
    }


    private boolean isValidRange(long rangStart, long rangeEnd, long fileLength) {
   return rangStart <= rangeEnd && rangStart >=0 && rangeEnd < fileLength;
    }

    private ResponseEntity<Resource> buildFullVudeoResponce(Resource resource, String contectType, String filename, long fileLength) {

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contectType))
                .header(HttpHeaders.CONTENT_DISPOSITION,"inline; filename=\"" + filename + "\"")
                .header(HttpHeaders.ACCEPT_RANGES,"bytes")
                .header(HttpHeaders.CONTENT_LENGTH,String.valueOf(fileLength))
                .body(resource);

    }

    private boolean isFullcontentRequest(String rangeHeader) {

        return rangeHeader == null ||rangeHeader.isEmpty();
    }

    private String sotreFile(MultipartFile file, Path storageLocation) {
        String fileExtenion = FileHandleUtil.extractFileExtention(file.getOriginalFilename());
        final var uuid = UUID.randomUUID().toString();
        final var filename = uuid + fileExtenion;
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Failed to store empty file " + filename);
            }
            Path targetLocation = storageLocation.resolve(filename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            throw new RuntimeException("Filed to store file" + filename, e);
        }
        return uuid;
    }

}
