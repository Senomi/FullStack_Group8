package com.university.sfis.common.service;

import java.nio.file.Path;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Shared file storage abstraction for Excel uploads, medical certificates and transcripts.
 */
public interface FileStorageService {

    String store(MultipartFile file, String subdirectory);

    Resource load(String relativePath);

    void delete(String relativePath);

    Path resolve(String relativePath);
}
