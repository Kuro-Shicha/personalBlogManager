package com.example.personalblogmanager.controller;

import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.Result;
import com.example.personalblogmanager.dto.CommentRequest;
import com.example.personalblogmanager.dto.CommentVO;
import com.example.personalblogmanager.entity.Comment;
import com.example.personalblogmanager.service.CommentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public Result<List<CommentVO>> list(@RequestParam Integer articleId) {
        return Result.success(commentService.listByArticle(articleId));
    }

    @PostMapping
    public Result<Comment> create(@RequestBody CommentRequest request) {
        Integer currentUserId = AuthContext.getSession() == null ? null : AuthContext.getSession().getUserId();
        return Result.success(commentService.create(currentUserId, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        commentService.delete(AuthContext.requireUserId(), id);
        return Result.success();
    }
}
