package com.example.personalblogmanager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("blog_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String username;
    private String password;
    private String role;
    private String nickname;
    private String avatar;
    private String intro;
    private Integer loginFailCount;
    private LocalDateTime lockUntil;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
