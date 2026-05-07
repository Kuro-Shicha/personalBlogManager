package com.example.personalblogmanager.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleSummaryVO {
    private Integer id;
    private Integer userId;
    private String title;
    private String summary;
    private String cover;
    private String status;
    private Integer views;
    private LocalDateTime createTime;
    private String authorName;
    private String categoryName;
    private List<String> tags;
}
