package com.example.personalblogmanager.service.impl;

import com.example.personalblogmanager.entity.OperationLog;
import com.example.personalblogmanager.mapper.OperationLogMapper;
import com.example.personalblogmanager.service.OperationLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    public OperationLogServiceImpl(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public void record(Integer userId, String type, String content) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setOperationType(type);
        log.setOperationContent(content);
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }
}
