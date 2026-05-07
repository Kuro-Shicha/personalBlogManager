package com.example.personalblogmanager.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.ApiException;
import com.example.personalblogmanager.dto.ArticleDetailVO;
import com.example.personalblogmanager.dto.ArticleSaveRequest;
import com.example.personalblogmanager.dto.ArticleSummaryVO;
import com.example.personalblogmanager.dto.CommentVO;
import com.example.personalblogmanager.entity.Article;
import com.example.personalblogmanager.entity.ArticleTag;
import com.example.personalblogmanager.entity.Category;
import com.example.personalblogmanager.entity.Tag;
import com.example.personalblogmanager.entity.User;
import com.example.personalblogmanager.mapper.ArticleMapper;
import com.example.personalblogmanager.mapper.ArticleTagMapper;
import com.example.personalblogmanager.mapper.CategoryMapper;
import com.example.personalblogmanager.mapper.TagMapper;
import com.example.personalblogmanager.mapper.UserMapper;
import com.example.personalblogmanager.service.ArticleService;
import com.example.personalblogmanager.service.CommentService;
import com.example.personalblogmanager.service.OperationLogService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final ArticleTagMapper articleTagMapper;
    private final UserMapper userMapper;
    private final CommentService commentService;
    private final OperationLogService operationLogService;

    public ArticleServiceImpl(CategoryMapper categoryMapper, TagMapper tagMapper, ArticleTagMapper articleTagMapper,
                              UserMapper userMapper, CommentService commentService, OperationLogService operationLogService) {
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.articleTagMapper = articleTagMapper;
        this.userMapper = userMapper;
        this.commentService = commentService;
        this.operationLogService = operationLogService;
    }

    @Override
    public Article create(Integer userId, ArticleSaveRequest request) {
        validateArticleRequest(request);
        Article article = new Article();
        fillArticle(article, userId, request);
        article.setViews(0);
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        save(article);
        saveArticleTags(article.getId(), request.getTagIds());
        operationLogService.record(userId, "CREATE_ARTICLE", "新增文章：" + article.getTitle());
        return article;
    }

    @Override
    public Article update(Integer userId, Integer id, ArticleSaveRequest request) {
        validateArticleRequest(request);
        Article article = getEditableArticle(userId, id);
        fillArticle(article, userId, request);
        article.setUpdateTime(LocalDateTime.now());
        updateById(article);
        articleTagMapper.delete(Wrappers.<ArticleTag>lambdaQuery().eq(ArticleTag::getArticleId, id));
        saveArticleTags(id, request.getTagIds());
        operationLogService.record(userId, "UPDATE_ARTICLE", "修改文章：" + article.getTitle());
        return article;
    }

    @Override
    public void delete(Integer userId, Integer id) {
        Article article = getDeletableArticle(userId, id);
        removeById(id);
        articleTagMapper.delete(Wrappers.<ArticleTag>lambdaQuery().eq(ArticleTag::getArticleId, id));
        operationLogService.record(userId, "DELETE_ARTICLE", "删除文章：" + article.getTitle());
    }

    @Override
    public ArticleDetailVO detail(Integer id, Integer currentUserId) {
        Article article = getById(id);
        if (article == null) {
            throw new ApiException("文章不存在");
        }
        if (!"PUBLISHED".equals(article.getStatus()) && !Objects.equals(article.getUserId(), currentUserId) && !AuthContext.isAdmin()) {
            throw new ApiException("文章暂未公开");
        }
        if ("PUBLISHED".equals(article.getStatus())) {
            article.setViews(article.getViews() == null ? 1 : article.getViews() + 1);
            updateById(article);
        }
        ArticleDetailVO detailVO = new ArticleDetailVO();
        BeanUtils.copyProperties(article, detailVO);
        Category category = categoryMapper.selectById(article.getCategoryId());
        if (category != null) {
            detailVO.setCategoryName(category.getName());
        }
        User user = userMapper.selectById(article.getUserId());
        if (user != null) {
            detailVO.setAuthorName(user.getNickname());
        }
        List<ArticleTag> articleTags = articleTagMapper.selectList(Wrappers.<ArticleTag>lambdaQuery().eq(ArticleTag::getArticleId, id));
        List<Integer> tagIds = new ArrayList<>();
        List<String> tagNames = new ArrayList<>();
        for (ArticleTag articleTag : articleTags) {
            Tag tag = tagMapper.selectById(articleTag.getTagId());
            if (tag != null) {
                tagIds.add(tag.getId());
                tagNames.add(tag.getName());
            }
        }
        detailVO.setTagIds(tagIds);
        detailVO.setTags(tagNames);
        List<CommentVO> comments = commentService.listByArticle(id);
        detailVO.setComments(comments);
        return detailVO;
    }

    @Override
    public List<ArticleSummaryVO> publicList(String keyword, Integer categoryId, Integer tagId) {
        List<Article> articles = lambdaQuery()
                .eq(Article::getStatus, "PUBLISHED")
                .like(StringUtils.hasText(keyword), Article::getTitle, keyword)
                .eq(categoryId != null, Article::getCategoryId, categoryId)
                .orderByDesc(Article::getCreateTime)
                .list();
        return filterAndConvertArticles(articles, tagId);
    }

    @Override
    public List<ArticleSummaryVO> mine(Integer userId) {
        List<Article> articles = AuthContext.isAdmin()
                ? lambdaQuery().orderByDesc(Article::getUpdateTime).list()
                : lambdaQuery().eq(Article::getUserId, userId).orderByDesc(Article::getUpdateTime).list();
        return filterAndConvertArticles(articles, null);
    }

    @Override
    public List<ArticleSummaryVO> hotList() {
        List<Article> articles = lambdaQuery().eq(Article::getStatus, "PUBLISHED").orderByDesc(Article::getViews).last("limit 5").list();
        return filterAndConvertArticles(articles, null);
    }

    private void validateArticleRequest(ArticleSaveRequest request) {
        if (!StringUtils.hasText(request.getTitle())) {
            throw new ApiException("文章标题不能为空");
        }
        if (!StringUtils.hasText(request.getContent())) {
            throw new ApiException("文章内容不能为空");
        }
        if (request.getCategoryId() == null) {
            throw new ApiException("请选择文章分类");
        }
        if(request.getTitle().length()>20){
            throw new ApiException("文章标题不能超过20个字符");
        }
        if(request.getSummary().length()>50){
            throw new ApiException("文章摘要不能超过50个字符");
        }
        if(request.getContent().length()>500){
            throw new ApiException("文章内容不能超过500个字符");
        }

        Category category = categoryMapper.selectById(request.getCategoryId());
        if (category == null) {
            throw new ApiException("分类不存在或无权使用");
        }
        if (request.getTagIds() != null) {
            if(request.getTagIds().size()>3)
                throw new ApiException("标签数量不能超过3个");
            for (Integer tagId : request.getTagIds()) {
                if (tagId == null) {
                    continue;
                }
                Tag tag = tagMapper.selectById(tagId);
                if (tag == null) {
                    throw new ApiException("部分标签不存在");
                }
            }

        }
        if (!StringUtils.hasText(request.getStatus())) {
            request.setStatus("DRAFT");
        }
    }

    private void fillArticle(Article article, Integer userId, ArticleSaveRequest request) {
        article.setUserId(userId);
        article.setTitle(request.getTitle().trim());
        article.setSummary(StringUtils.hasText(request.getSummary()) ? request.getSummary().trim() : buildSummary(request.getContent()));
        article.setContent(request.getContent());
        article.setCover(request.getCover());
        article.setCategoryId(request.getCategoryId());
        article.setStatus("PUBLISHED".equalsIgnoreCase(request.getStatus()) ? "PUBLISHED" : "DRAFT");
    }

    private String buildSummary(String content) {
        String plainText = content.replaceAll("<[^>]*>", "").trim();
        return plainText.length() <= 120 ? plainText : plainText.substring(0, 120) + "...";
    }

    private void saveArticleTags(Integer articleId, List<Integer> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        for (Integer tagId : tagIds) {
            if (tagId == null) {
                continue;
            }
            Tag tag = tagMapper.selectById(tagId);
            if (tag == null) {
                continue;
            }
            ArticleTag articleTag = new ArticleTag();
            articleTag.setArticleId(articleId);
            articleTag.setTagId(tagId);
            articleTagMapper.insert(articleTag);
        }
    }

    private Article getEditableArticle(Integer userId, Integer id) {
        Article article = getById(id);
        if (article == null) {
            throw new ApiException("文章不存在");
        }
        if (!Objects.equals(article.getUserId(), userId)) {
            throw new ApiException("文章不存在或无权操作");
        }
        return article;
    }

    private Article getDeletableArticle(Integer userId, Integer id) {
        Article article = getById(id);
        if (article == null) {
            throw new ApiException("文章不存在");
        }
        if (!AuthContext.isAdmin() && !Objects.equals(article.getUserId(), userId)) {
            throw new ApiException("文章不存在或无权操作");
        }
        return article;
    }

    private List<ArticleSummaryVO> filterAndConvertArticles(List<Article> articles, Integer tagId) {
        if (articles == null || articles.isEmpty()) {
            return Collections.emptyList();
        }
        List<ArticleSummaryVO> results = new ArrayList<>();
        for (Article article : articles) {
            List<ArticleTag> articleTags = articleTagMapper.selectList(
                    Wrappers.<ArticleTag>lambdaQuery().eq(ArticleTag::getArticleId, article.getId())
            );
            if (tagId != null && articleTags.stream().noneMatch(item -> tagId.equals(item.getTagId()))) {
                continue;
            }
            ArticleSummaryVO vo = new ArticleSummaryVO();
            BeanUtils.copyProperties(article, vo);
            User author = userMapper.selectById(article.getUserId());
            vo.setAuthorName(author == null ? "匿名用户" : author.getNickname());
            Category category = categoryMapper.selectById(article.getCategoryId());
            vo.setCategoryName(category == null ? "" : category.getName());
            List<String> tags = new ArrayList<>();
            for (ArticleTag articleTag : articleTags) {
                Tag tag = tagMapper.selectById(articleTag.getTagId());
                if (tag != null) {
                    tags.add(tag.getName());
                }
            }
            vo.setTags(tags);
            results.add(vo);
        }
        return results;
    }
}
