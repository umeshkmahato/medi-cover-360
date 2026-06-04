package com.medicover360.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@Profile("local")
public class LocalObjectStorageService implements ObjectStorageService {

    private final Path rootDir;
    private final String bucket;

    public LocalObjectStorageService(@Value("${app.local.storage-dir:./.local-storage}") String storageDir,
                                     @Value("${aws.s3.bucket:medicover360-local}") String bucket) {
        this.rootDir = Paths.get(storageDir).resolve("s3");
        this.bucket = bucket;
        try {
            Files.createDirectories(this.rootDir.resolve(bucket));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @Override
    public String upload(String key, byte[] bytes, String contentType) {
        Path file = resolvePath(key);
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, bytes);
            return file.toUri().toString();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @Override
    public String presignedGetUrl(String key) {
        return resolvePath(key).toUri().toString();
    }

    private Path resolvePath(String key) {
        return rootDir.resolve(bucket).resolve(key);
    }
}

