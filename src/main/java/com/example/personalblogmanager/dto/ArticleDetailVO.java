package com.example.personalblogmanager.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleDetailVO {
    private Integer id;
    private String title;
    private String summary;
    private String content;
    private String cover;
    private String status;
    private Integer views;
    private Integer categoryId;
    private String categoryName;
    private Integer userId;
    private String authorName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<Integer> tagIds;
    private List<String> tags;
    private List<CommentVO> comments;
}
