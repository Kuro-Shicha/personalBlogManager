package com.example.personalblogmanager.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private Auth auth = new Auth();
    private Upload upload = new Upload();

    @Data
    public static class Auth {
        private String headerName = "X-Auth-Token";
        private Integer expireHours = 12;
    }

    @Data
    public static class Upload {
        private String dir = "uploads";
        private String accessPath = "/uploads/**";
    }
}
