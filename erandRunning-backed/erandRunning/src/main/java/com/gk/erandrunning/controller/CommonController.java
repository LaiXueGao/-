package com.gk.erandrunning.controller;

import com.gk.erandrunning.common.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/common")
public class CommonController {

    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newName = UUID.randomUUID().toString() + extension;
        
        String uploadDir = "d:/erandRunning-backed/erandRunning/src/main/resources/static/images/";
        File dir = new File(uploadDir);
        if(!dir.exists()) dir.mkdirs();
        
        file.transferTo(new File(uploadDir + newName));
        
        String url = "http://localhost:8080/images/" + newName;
        return Result.success(Map.of("url", url));
    }
}
