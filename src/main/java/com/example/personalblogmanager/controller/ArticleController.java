package com.example.personalblogmanager.controller;

import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.Result;
import com.example.personalblogmanager.dto.ArticleDetailVO;
import com.example.personalblogmanager.dto.ArticleSaveRequest;
import com.example.personalblogmanager.dto.ArticleSummaryVO;
import com.example.personalblogmanager.entity.Article;
import com.example.personalblogmanager.service.ArticleService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/public")
    public Result<List<ArticleSummaryVO>> publicList(@RequestParam(required = false) String keyword,
                                                     @RequestParam(required = false) Integer categoryId,
                                                     @RequestParam(required = false) Integer tagId) {
        return Result.success(articleService.publicList(keyword, categoryId, tagId));
    }

    @GetMapping("/hot")
    public Result<List<ArticleSummaryVO>> hotList() {
        return Result.success(articleService.hotList());
    }

    @GetMapping("/mine")
    public Result<List<ArticleSummaryVO>> mine() {
        return Result.success(articleService.mine(AuthContext.requireUserId()));
    }

    @GetMapping("/{id}")
    public Result<ArticleDetailVO> detail(@PathVariable Integer id) {
        Integer currentUserId = AuthContext.getSession() == null ? null : AuthContext.getSession().getUserId();
        return Result.success(articleService.detail(id, currentUserId));
    }

    @PostMapping
    public Result<Article> create(@RequestBody ArticleSaveRequest request) {
        return Result.success(articleService.create(AuthContext.requireUserId(), request));
    }

    @PutMapping("/{id}")
    public Result<Article> update(@PathVariable Integer id, @RequestBody ArticleSaveRequest request) {
        return Result.success(articleService.update(AuthContext.requireUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        articleService.delete(AuthContext.requireUserId(), id);
        return Result.success();
    }
}
