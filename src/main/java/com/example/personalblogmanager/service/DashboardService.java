package com.example.personalblogmanager.service;

import com.example.personalblogmanager.dto.DashboardVO;

public interface DashboardService {
    DashboardVO summary(Integer userId);
}
