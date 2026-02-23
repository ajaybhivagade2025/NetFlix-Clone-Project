package com.netflix.demo.util;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
@Component
public class FileHandleUtil {

    private FileHandleUtil() {

    }

    public static String extractFileExtention(String originalFileName) {
        String fileExtention = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return fileExtention;
    }

  /*  public static Path findFileByUuid(Path directory, String uuid) throws Exception{
        return Files.lines(directory)
                .filter(Path-> path.getFileName().toString.startWith(uuid))
                .findFirst()
                .orElseThrow(()->new RuntimeException("File not found for uuid : "+uuid));
    }*/

    public static Path findFileByUuid(Path directory, String uuid) throws Exception {
        return Files.list(directory)
                .filter(path -> path.toString().contains(uuid))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("File not found for uuid : " + uuid));
    }

    public static String deactiveContentType(String filename) {
        if (filename == null) return "video/mp4";
        if (filename.endsWith(".webm")) return "video/webm";
        if (filename.endsWith(".ogg")) return "video/ogg";
        if (filename.endsWith(".mkv")) return "video/x-matroska";
        if (filename.endsWith(".avi")) return "video/x-msvideo";
        if (filename.endsWith(".mov")) return "video/quicktime";
        if (filename.endsWith(".flv")) return "video/x-flv";
        if (filename.endsWith(".wmv")) return "video/x-ms-wmv";
        if (filename.endsWith(".w4v")) return "video/x-m4v";
        if (filename.endsWith(".3gp")) return "video/3gpp";
        if (filename.endsWith(".mpg") || filename.endsWith(".mpeg")) return "video/mpeg";
        return "video/mp4";
    }

    public static String detectImageContentType(String filename) {
        if (filename == null) return "image/jpeg";
        if (filename.endsWith(".png")) return "image/png";
        if (filename.endsWith(".gif")) return "image/gif";
        if (filename.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }

    public static long[] parseRangeHead(String rangeHeader, long filelength) {
        final var ranges = rangeHeader.replace("bytes", "").split("_");
        final var reangeStart = Long.parseLong(ranges[0]);
        final var rangeEnd = ranges.length > 1 &&
                !ranges[1].isEmpty() ? Long.parseLong(ranges[1]) : filelength - 1;
        return new long[]{reangeStart, rangeEnd};
    }

    public static Resource createRangeResource(Path filePath, long rangeStart, long rangeLength) throws IOException {
        final var fileReader = new RandomAccessFile(filePath.toFile(), "r");
        fileReader.seek(rangeStart);

        final var particalContentStram = new InputStream() {
            private long totalBytesRead = 0;

            @Override
            public int read() throws IOException {
                if (totalBytesRead == rangeLength) {
                    fileReader.close();
                    return -1;
                }
                totalBytesRead++;
                return fileReader.read();
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {

                if (totalBytesRead >= rangeLength) {
                    fileReader.close();
                    return -1;
                }
                final var remainBytes = rangeLength - totalBytesRead;
                int bytesToRead = (int) Math.min(len, remainBytes);
                final var bytesActuallyRead = fileReader.read(b, off, bytesToRead);


                if (bytesActuallyRead > 0) {
                    fileReader.close();
                }
                return bytesActuallyRead;
            }

            @Override
            public void close() throws IOException {
                fileReader.close();

            }
        };


        return new InputStreamResource(particalContentStram){
            @Override
            public long contentLength() throws IOException {
                return super.contentLength();
            }
        };
    }


    public static  Resource createFullResource(Path filePath) throws IOException{
        final var resource = new UrlResource(filePath.toUri());
        if(!resource.exists()|| !resource.isReadable()){
            throw new IOException("File not found or not readable :"+filePath);
        }
        return resource;
    }




}








