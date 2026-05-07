package com.example.personalblogmanager.controller;

import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.Result;
import com.example.personalblogmanager.dto.CategoryRequest;
import com.example.personalblogmanager.dto.CategoryVO;
import com.example.personalblogmanager.entity.Category;
import com.example.personalblogmanager.service.CategoryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/public")
    public Result<List<CategoryVO>> publicList() {
        return Result.success(categoryService.publicList());
    }

    @GetMapping
    public Result<List<CategoryVO>> list() {
        return Result.success(categoryService.listByUser(AuthContext.requireUserId()));
    }

    @PostMapping
    public Result<Category> create(@RequestBody CategoryRequest request) {
        return Result.success(categoryService.create(AuthContext.requireUserId(), request));
    }

    @PutMapping("/{id}")
    public Result<Category> update(@PathVariable Integer id, @RequestBody CategoryRequest request) {
        return Result.success(categoryService.update(AuthContext.requireUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        categoryService.delete(AuthContext.requireUserId(), id);
        return Result.success();
    }
}
