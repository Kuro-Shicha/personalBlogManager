package com.example.personalblogmanager.service.impl;

import com.example.personalblogmanager.common.ApiException;
import com.example.personalblogmanager.config.AppProperties;
import com.example.personalblogmanager.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png");

    private final AppProperties appProperties;

    public FileServiceImpl(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException("请选择要上传的图片");
        }
        String filename = file.getOriginalFilename();
        String extension = StringUtils.getFilenameExtension(filename);
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new ApiException("仅支持 jpg、jpeg、png 格式图片");
        }
        try {
            Path uploadDir = Paths.get(appProperties.getUpload().getDir());
            Files.createDirectories(uploadDir);
            String targetName = UUID.randomUUID().toString().replace("-", "") + "." + extension.toLowerCase();
            Path targetPath = uploadDir.resolve(targetName);
            file.transferTo(targetPath);
            return "/uploads/" + targetName;
        } catch (IOException exception) {
            throw new ApiException("图片上传失败");
        }
    }
}
