package com.example.personalblogmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.personalblogmanager.dto.CategoryRequest;
import com.example.personalblogmanager.dto.CategoryVO;
import com.example.personalblogmanager.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {
    List<CategoryVO> publicList();

    List<CategoryVO> listByUser(Integer userId);

    Category create(Integer userId, CategoryRequest request);

    Category update(Integer userId, Integer id, CategoryRequest request);

    void delete(Integer userId, Integer id);
}
