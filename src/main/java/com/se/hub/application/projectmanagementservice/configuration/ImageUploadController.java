package com.se.hub.application.projectmanagementservice.configuration;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageUploadController {
    private final Cloudinary cloudinary;

    private static final String URL = "url";

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    public GenericResponse<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return GenericResponse.<String>builder()
                    .message(MessageDTO.builder()
                            .messageCode(MessageCodeConstant.M003_NOT_FOUND)
                            .messageDetail(MessageConstant.DATA_NOT_FOUND)
                            .build())
                    .build();
        }
        try {
            Map<String, Object> uploadOptions = ObjectUtils.asMap(
                    "timestamp", System.currentTimeMillis() / 1000L,
                    "resource_type", "auto"
            );
            Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadOptions);
            return GenericResponse.<String>builder()
                    .data(uploadResult.get(URL).toString())
                    .message(MessageDTO.builder()
                            .messageCode(MessageCodeConstant.M001_SUCCESS)
                            .messageDetail(MessageConstant.SUCCESS)
                            .build())
                    .build();
        } catch (IOException e) {
            return GenericResponse.<String>builder()
                    .data(MessageConstant.UPLOAD_FILE_FAIL + e.getMessage())
                    .message(MessageDTO.builder()
                            .messageCode(MessageCodeConstant.M024_UPLOAD_FILE_FAIL)
                            .messageDetail(MessageConstant.UPLOAD_FILE_FAIL)
                            .build())
                    .build();
        }
    }
}
