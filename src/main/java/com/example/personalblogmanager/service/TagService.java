package com.example.personalblogmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.personalblogmanager.dto.TagRequest;
import com.example.personalblogmanager.dto.TagVO;
import com.example.personalblogmanager.entity.Tag;

import java.util.List;

public interface TagService extends IService<Tag> {
    List<TagVO> publicList();

    List<TagVO> listByUser(Integer userId);

    Tag create(Integer userId, TagRequest request);

    Tag update(Integer userId, Integer id, TagRequest request);

    void delete(Integer userId, Integer id);
}
