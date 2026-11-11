package com.codilog.back.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    private final String uploadPath = "D:/workspace/codilog-back/uploads/";

    public String save(MultipartFile file) throws IOException {

        File folder = new File(uploadPath);

        if(!folder.exists()) {
            folder.mkdirs();
        }

        String originalName = file.getOriginalFilename();

        String extension = "";

        if(originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }

        String savedName = UUID.randomUUID() + extension;

        file.transferTo(new File(uploadPath + savedName));

        return "/uploads/" + savedName;

    }

    public void delete(String imageUrl) {
        try {
            Path path = Paths.get(uploadPath, imageUrl.replace("/uploads/", ""));

            Files.deleteIfExists(path);

        } catch (IOException e) {
            throw new RuntimeException("파일 삭제 실패", e);
        }
    }
}
