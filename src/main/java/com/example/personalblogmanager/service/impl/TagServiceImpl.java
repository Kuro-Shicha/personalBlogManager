package com.example.personalblogmanager.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.ApiException;
import com.example.personalblogmanager.dto.TagRequest;
import com.example.personalblogmanager.dto.TagVO;
import com.example.personalblogmanager.entity.ArticleTag;
import com.example.personalblogmanager.entity.Tag;
import com.example.personalblogmanager.mapper.ArticleTagMapper;
import com.example.personalblogmanager.mapper.TagMapper;
import com.example.personalblogmanager.service.OperationLogService;
import com.example.personalblogmanager.service.TagService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    private final ArticleTagMapper articleTagMapper;
    private final OperationLogService operationLogService;

    public TagServiceImpl(ArticleTagMapper articleTagMapper, OperationLogService operationLogService) {
        this.articleTagMapper = articleTagMapper;
        this.operationLogService = operationLogService;
    }

    @Override
    public List<TagVO> publicList() {
        return buildTagList();
    }

    @Override
    public List<TagVO> listByUser(Integer userId) {
        return buildTagList();
    }

    @Override
    public Tag create(Integer userId, TagRequest request) {
        AuthContext.requireAdmin();
        if (!StringUtils.hasText(request.getName())) {
            throw new ApiException("标签名称不能为空");
        }
        boolean exists = lambdaQuery().eq(Tag::getName, request.getName().trim()).exists();
        if (exists) {
            throw new ApiException("标签名称已存在");
        }
        Tag tag = new Tag();
        tag.setUserId(userId);
        tag.setName(request.getName().trim());
        tag.setCreateTime(LocalDateTime.now());
        tag.setUpdateTime(LocalDateTime.now());
        save(tag);
        operationLogService.record(userId, "CREATE_TAG", "新增标签：" + tag.getName());
        return tag;
    }

    @Override
    public Tag update(Integer userId, Integer id, TagRequest request) {
        AuthContext.requireAdmin();
        Tag tag = getTag(id);
        if (!StringUtils.hasText(request.getName())) {
            throw new ApiException("标签名称不能为空");
        }
        boolean exists = lambdaQuery()
                .eq(Tag::getName, request.getName().trim())
                .ne(Tag::getId, id)
                .exists();
        if (exists) {
            throw new ApiException("标签名称已存在");
        }
        tag.setName(request.getName().trim());
        tag.setUpdateTime(LocalDateTime.now());
        updateById(tag);
        operationLogService.record(userId, "UPDATE_TAG", "修改标签：" + tag.getName());
        return tag;
    }

    @Override
    public void delete(Integer userId, Integer id) {
        AuthContext.requireAdmin();
        Tag tag = getTag(id);
        Long count = articleTagMapper.selectCount(Wrappers.<ArticleTag>lambdaQuery().eq(ArticleTag::getTagId, id));
        if (count > 0) {
            throw new ApiException("该标签已被文章使用，暂时无法删除");
        }
        removeById(id);
        operationLogService.record(userId, "DELETE_TAG", "删除标签：" + tag.getName());
    }

    private List<TagVO> buildTagList() {
        List<Tag> tags = lambdaQuery().orderByDesc(Tag::getCreateTime).list();
        List<TagVO> results = new ArrayList<>();
        for (Tag tag : tags) {
            TagVO vo = new TagVO();
            vo.setId(tag.getId());
            vo.setName(tag.getName());
            vo.setArticleCount(articleTagMapper.selectCount(Wrappers.<ArticleTag>lambdaQuery().eq(ArticleTag::getTagId, tag.getId())));
            results.add(vo);
        }
        return results;
    }

    private Tag getTag(Integer id) {
        Tag tag = lambdaQuery().eq(Tag::getId, id).one();
        if (tag == null) {
            throw new ApiException("标签不存在");
        }
        return tag;
    }
}