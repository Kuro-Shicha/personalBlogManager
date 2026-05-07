package com.example.personalblogmanager.controller;

import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.Result;
import com.example.personalblogmanager.dto.TagRequest;
import com.example.personalblogmanager.dto.TagVO;
import com.example.personalblogmanager.entity.Tag;
import com.example.personalblogmanager.service.TagService;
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
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/public")
    public Result<List<TagVO>> publicList() {
        return Result.success(tagService.publicList());
    }

    @GetMapping
    public Result<List<TagVO>> list() {
        return Result.success(tagService.listByUser(AuthContext.requireUserId()));
    }

    @PostMapping
    public Result<Tag> create(@RequestBody TagRequest request) {
        return Result.success(tagService.create(AuthContext.requireUserId(), request));
    }

    @PutMapping("/{id}")
    public Result<Tag> update(@PathVariable Integer id, @RequestBody TagRequest request) {
        return Result.success(tagService.update(AuthContext.requireUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        tagService.delete(AuthContext.requireUserId(), id);
        return Result.success();
    }
}
