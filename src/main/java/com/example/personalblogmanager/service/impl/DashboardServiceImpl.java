package com.example.personalblogmanager.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.dto.DashboardVO;
import com.example.personalblogmanager.entity.Article;
import com.example.personalblogmanager.entity.Category;
import com.example.personalblogmanager.entity.Comment;
import com.example.personalblogmanager.entity.Tag;
import com.example.personalblogmanager.mapper.ArticleMapper;
import com.example.personalblogmanager.mapper.CategoryMapper;
import com.example.personalblogmanager.mapper.CommentMapper;
import com.example.personalblogmanager.mapper.TagMapper;
import com.example.personalblogmanager.service.DashboardService;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final ArticleMapper articleMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final CommentMapper commentMapper;

    public DashboardServiceImpl(ArticleMapper articleMapper, CategoryMapper categoryMapper, TagMapper tagMapper, CommentMapper commentMapper) {
        this.articleMapper = articleMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.commentMapper = commentMapper;
    }

    @Override
    public DashboardVO summary(Integer userId) {
        DashboardVO vo = new DashboardVO();
        if (AuthContext.isAdmin()) {
            vo.setArticleCount(articleMapper.selectCount(null));
            vo.setPublishedCount(articleMapper.selectCount(Wrappers.<Article>lambdaQuery().eq(Article::getStatus, "PUBLISHED")));
            vo.setDraftCount(articleMapper.selectCount(Wrappers.<Article>lambdaQuery().eq(Article::getStatus, "DRAFT")));
            vo.setCategoryCount(categoryMapper.selectCount(null));
            vo.setTagCount(tagMapper.selectCount(null));
            vo.setCommentCount(commentMapper.selectCount(null));
            return vo;
        }
        vo.setArticleCount(articleMapper.selectCount(Wrappers.<Article>lambdaQuery().eq(Article::getUserId, userId)));
        vo.setPublishedCount(articleMapper.selectCount(Wrappers.<Article>lambdaQuery().eq(Article::getUserId, userId).eq(Article::getStatus, "PUBLISHED")));
        vo.setDraftCount(articleMapper.selectCount(Wrappers.<Article>lambdaQuery().eq(Article::getUserId, userId).eq(Article::getStatus, "DRAFT")));
        vo.setCategoryCount(categoryMapper.selectCount(null));
        vo.setTagCount(tagMapper.selectCount(null));
        vo.setCommentCount(commentMapper.selectCount(Wrappers.<Comment>lambdaQuery().eq(Comment::getUserId, userId)));
        return vo;
    }
}
