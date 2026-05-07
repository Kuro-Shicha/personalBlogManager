package com.example.personalblogmanager.dto;

import lombok.Data;

@Data
public class CategoryVO {
    private Integer id;
    private String name;
    private Long articleCount;
}
