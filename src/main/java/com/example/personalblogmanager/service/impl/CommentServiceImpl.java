package com.example.personalblogmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.ApiException;
import com.example.personalblogmanager.dto.CommentRequest;
import com.example.personalblogmanager.dto.CommentVO;
import com.example.personalblogmanager.entity.Article;
import com.example.personalblogmanager.entity.Comment;
import com.example.personalblogmanager.mapper.ArticleMapper;
import com.example.personalblogmanager.mapper.CommentMapper;
import com.example.personalblogmanager.service.CommentService;
import com.example.personalblogmanager.service.OperationLogService;
import com.example.personalblogmanager.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private static final List<String> BLOCKED_WORDS = List.of("违法", "低俗", "攻击");

    private final ArticleMapper articleMapper;
    private final UserService userService;
    private final OperationLogService operationLogService;

    public CommentServiceImpl(ArticleMapper articleMapper, UserService userService, OperationLogService operationLogService) {
        this.articleMapper = articleMapper;
        this.userService = userService;
        this.operationLogService = operationLogService;
    }

    @Override
    public Comment create(Integer currentUserId, CommentRequest request) {
        if (currentUserId == null) {
            throw new ApiException("请先登录后再评论");
        }
        if (request.getArticleId() == null) {
            throw new ApiException("请选择评论文章");
        }
        if (!StringUtils.hasText(request.getContent())) {
            throw new ApiException("评论内容不能为空");
        }
        for (String blockedWord : BLOCKED_WORDS) {
            if (request.getContent().contains(blockedWord)) {
                throw new ApiException("评论内容包含敏感词，请修改后重试");
            }
        }
        Article article = articleMapper.selectById(request.getArticleId());
        if (article == null || !"PUBLISHED".equals(article.getStatus())) {
            throw new ApiException("文章不存在或暂不可评论");
        }
        Comment comment = new Comment();
        comment.setArticleId(request.getArticleId());
        comment.setUserId(currentUserId);
        comment.setUsername(userService.getById(currentUserId).getNickname());
        comment.setContent(request.getContent().trim());
        comment.setCreateTime(LocalDateTime.now());
        save(comment);
        return comment;
    }

    @Override
    public List<CommentVO> listByArticle(Integer articleId) {
        List<Comment> comments = lambdaQuery().eq(Comment::getArticleId, articleId).orderByDesc(Comment::getCreateTime).list();
        List<CommentVO> results = new ArrayList<>();
        for (Comment comment : comments) {
            CommentVO vo = new CommentVO();
            BeanUtils.copyProperties(comment, vo);
            results.add(vo);
        }
        return results;
    }

    @Override
    public void delete(Integer currentUserId, Integer commentId) {
        Comment comment = getById(commentId);
        if (comment == null) {
            throw new ApiException("评论不存在");
        }
        boolean canDelete = comment.getUserId() != null && comment.getUserId().equals(currentUserId);
        if (!canDelete && !AuthContext.isAdmin()) {
            throw new ApiException("没有权限删除该评论");
        }
        removeById(commentId);
        operationLogService.record(currentUserId, "DELETE_COMMENT", "删除评论：" + commentId);
    }
}