package com.example.personalblogmanager.service;

public interface OperationLogService {
    void record(Integer userId, String type, String content);
}
