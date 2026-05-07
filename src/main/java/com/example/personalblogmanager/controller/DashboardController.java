package com.example.personalblogmanager.controller;

import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.Result;
import com.example.personalblogmanager.dto.DashboardVO;
import com.example.personalblogmanager.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public Result<DashboardVO> summary() {
        return Result.success(dashboardService.summary(AuthContext.requireUserId()));
    }
}
