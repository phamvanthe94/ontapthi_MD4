package com.ra.service.imp;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UploadFileService {
    private final Cloudinary cloudinary;

    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        // Tạo public_id an toàn
        String original = file.getOriginalFilename();
        String base = (original == null) ? "upload" : original;
        if (base.contains(".")) base = base.substring(0, base.lastIndexOf('.'));

        String publicId = base.toLowerCase()
                .replaceAll("\\s+", "-")
                .replaceAll("[^a-z0-9\\-]", ""); // bỏ dấu/ký tự lạ

        Map<String, Object> uploadParams = ObjectUtils.asMap(
                "public_id", publicId,
                "resource_type", "image"
        );

        try {
            Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadParams);

            // Nên lưu URL vào DB
            return uploadResult.get("secure_url").toString();

            // Nếu muốn lưu định danh thì dùng:
            // return uploadResult.get("public_id").toString();
        } catch (IOException e) {
            throw new RuntimeException("Upload to Cloudinary failed", e);
        }
    }
}
