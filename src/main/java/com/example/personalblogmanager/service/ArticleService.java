package com.example.personalblogmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.personalblogmanager.dto.ArticleDetailVO;
import com.example.personalblogmanager.dto.ArticleSaveRequest;
import com.example.personalblogmanager.dto.ArticleSummaryVO;
import com.example.personalblogmanager.entity.Article;

import java.util.List;

public interface ArticleService extends IService<Article> {
    Article create(Integer userId, ArticleSaveRequest request);

    Article update(Integer userId, Integer id, ArticleSaveRequest request);

    void delete(Integer userId, Integer id);

    ArticleDetailVO detail(Integer id, Integer currentUserId);

    List<ArticleSummaryVO> publicList(String keyword, Integer categoryId, Integer tagId);

    List<ArticleSummaryVO> mine(Integer userId);

    List<ArticleSummaryVO> hotList();
}
