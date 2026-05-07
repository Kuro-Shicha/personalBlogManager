package com.example.personalblogmanager.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.ApiException;
import com.example.personalblogmanager.dto.CategoryRequest;
import com.example.personalblogmanager.dto.CategoryVO;
import com.example.personalblogmanager.entity.Article;
import com.example.personalblogmanager.entity.Category;
import com.example.personalblogmanager.mapper.ArticleMapper;
import com.example.personalblogmanager.mapper.CategoryMapper;
import com.example.personalblogmanager.service.CategoryService;
import com.example.personalblogmanager.service.OperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private final ArticleMapper articleMapper;
    private final OperationLogService operationLogService;

    public CategoryServiceImpl(ArticleMapper articleMapper, OperationLogService operationLogService) {
        this.articleMapper = articleMapper;
        this.operationLogService = operationLogService;
    }

    @Override
    public List<CategoryVO> publicList() {
        return buildCategoryList(true);
    }

    @Override
    public List<CategoryVO> listByUser(Integer userId) {
        return buildCategoryList(false);
    }

    @Override
    public Category create(Integer userId, CategoryRequest request) {
        AuthContext.requireAdmin();
        if (!StringUtils.hasText(request.getName())) {
            throw new ApiException("分类名称不能为空");
        }
        boolean exists = lambdaQuery().eq(Category::getName, request.getName().trim()).exists();
        if (exists) {
            throw new ApiException("分类名称已存在");
        }
        Category category = new Category();
        category.setUserId(userId);
        category.setName(request.getName().trim());
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        save(category);
        operationLogService.record(userId, "CREATE_CATEGORY", "新增分类：" + category.getName());
        return category;
    }

    @Override
    public Category update(Integer userId, Integer id, CategoryRequest request) {
        AuthContext.requireAdmin();
        Category category = getCategory(id);
        if (!StringUtils.hasText(request.getName())) {
            throw new ApiException("分类名称不能为空");
        }
        boolean exists = lambdaQuery()
                .eq(Category::getName, request.getName().trim())
                .ne(Category::getId, id)
                .exists();
        if (exists) {
            throw new ApiException("分类名称已存在");
        }
        category.setName(request.getName().trim());
        category.setUpdateTime(LocalDateTime.now());
        updateById(category);
        operationLogService.record(userId, "UPDATE_CATEGORY", "修改分类：" + category.getName());
        return category;
    }

    @Override
    public void delete(Integer userId, Integer id) {
        AuthContext.requireAdmin();
        Category category = getCategory(id);
        Long articleCount = articleMapper.selectCount(Wrappers.<Article>lambdaQuery().eq(Article::getCategoryId, id));
        if (articleCount > 0) {
            throw new ApiException("该分类下仍有关联文章，暂时无法删除");
        }
        removeById(id);
        operationLogService.record(userId, "DELETE_CATEGORY", "删除分类：" + category.getName());
    }

    private List<CategoryVO> buildCategoryList(boolean publishedOnly) {
        List<Category> categories = lambdaQuery().orderByDesc(Category::getCreateTime).list();
        List<CategoryVO> results = new ArrayList<>();
        for (Category category : categories) {
            CategoryVO vo = new CategoryVO();
            vo.setId(category.getId());
            vo.setName(category.getName());
            Long articleCount = articleMapper.selectCount(
                    publishedOnly
                            ? Wrappers.<Article>lambdaQuery()
                            .eq(Article::getCategoryId, category.getId())
                            .eq(Article::getStatus, "PUBLISHED")
                            : Wrappers.<Article>lambdaQuery().eq(Article::getCategoryId, category.getId())
            );
            vo.setArticleCount(articleCount);
            results.add(vo);
        }
        return results;
    }

    private Category getCategory(Integer id) {
        Category category = lambdaQuery().eq(Category::getId, id).one();
        if (category == null) {
            throw new ApiException("分类不存在");
        }
        return category;
    }
}