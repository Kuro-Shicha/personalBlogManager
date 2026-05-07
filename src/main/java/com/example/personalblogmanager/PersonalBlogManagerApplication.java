package com.example.personalblogmanager;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.personalblogmanager.mapper")
public class PersonalBlogManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PersonalBlogManagerApplication.class, args);
    }

}
