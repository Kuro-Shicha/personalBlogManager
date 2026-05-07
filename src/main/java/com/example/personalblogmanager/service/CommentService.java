package com.example.personalblogmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.personalblogmanager.dto.CommentRequest;
import com.example.personalblogmanager.dto.CommentVO;
import com.example.personalblogmanager.entity.Comment;

import java.util.List;

public interface CommentService extends IService<Comment> {
    Comment create(Integer currentUserId, CommentRequest request);

    List<CommentVO> listByArticle(Integer articleId);

    void delete(Integer currentUserId, Integer commentId);
}
