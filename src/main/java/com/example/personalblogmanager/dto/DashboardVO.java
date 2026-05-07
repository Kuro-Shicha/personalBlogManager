package com.example.personalblogmanager.dto;

import lombok.Data;

@Data
public class DashboardVO {
    private Long articleCount;
    private Long publishedCount;
    private Long draftCount;
    private Long categoryCount;
    private Long tagCount;
    private Long commentCount;
}
