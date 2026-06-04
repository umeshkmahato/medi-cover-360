package com.medicover360.service;

public interface ObjectStorageService {
    String upload(String key, byte[] bytes, String contentType);
    String presignedGetUrl(String key);
}

