package com.example.personalblogmanager.dto;

import lombok.Data;

import java.util.List;

@Data
public class ArticleSaveRequest {
    private String title;
    private String summary;
    private String content;
    private String cover;
    private Integer categoryId;
    private List<Integer> tagIds;
    private String status;
}
