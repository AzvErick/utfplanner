package com.utfplanner.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.notion")
@Getter
@Setter
public class NotionConfig {
    private String apiKey;
    private String apiVersion;
    private String baseUrl;
}
