package com.example.personalblogmanager.dto;

import lombok.Data;

@Data
public class CommentRequest {
    private Integer articleId;
    private String username;
    private String content;
}
