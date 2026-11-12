package com.codilog.back.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final Cloudinary cloudinary;

    // 이미지 업로드
    public UploadedImage save(MultipartFile file) throws IOException {
        Map uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "folder", "codilog",
                        "resource_type", "image"
                )
        );

        String imageUrl = (String) uploadResult.get("secure_url");
        String publicId = (String) uploadResult.get("public_id");

        return new UploadedImage(imageUrl, publicId);
    }

    // 이미지 삭제
    public void delete(String publicId) {

        if(publicId == null || publicId.isBlank()) {
            return;
        }

        try {
            cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap("invalidate", true)
            );
        } catch(IOException e) {
            throw new RuntimeException("Cloudinary 이미지 삭제 실패", e);
        }
    }

    // 업로드 결과
    public record UploadedImage(String imageUrl, String publicId) {

    }

}
