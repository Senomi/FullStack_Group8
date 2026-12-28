package com.university.sfis.common.service.impl;

import com.university.sfis.common.service.FileStorageService;
import com.university.sfis.exception.BadRequestException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path basePath;

    public FileStorageServiceImpl(@Value("${app.storage.base-path:./uploads}") String basePath) {
        this.basePath = Paths.get(basePath).toAbsolutePath().normalize();
    }

    @Override
    public String store(MultipartFile file, String subdirectory) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }
        String original = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        String safeName = UUID.randomUUID() + "-" + original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String relative = subdirectory + "/" + safeName;
        Path target = resolve(relative);
        try {
            Files.createDirectories(target.getParent());
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return relative;
        } catch (IOException ex) {
            throw new BadRequestException("Could not store file: " + original);
        }
    }

    @Override
    public Resource load(String relativePath) {
        try {
            Resource resource = new UrlResource(resolve(relativePath).toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new BadRequestException("File not found: " + relativePath);
            }
            return resource;
        } catch (IOException ex) {
            throw new BadRequestException("File not found: " + relativePath);
        }
    }

    @Override
    public void delete(String relativePath) {
        try {
            Files.deleteIfExists(resolve(relativePath));
        } catch (IOException ex) {
            log.warn("Could not delete stored file {}", relativePath, ex);
        }
    }

    @Override
    public Path resolve(String relativePath) {
        Path resolved = basePath.resolve(relativePath).normalize();
        if (!resolved.startsWith(basePath)) {
            throw new BadRequestException("Invalid storage path");
        }
        return resolved;
    }
}
