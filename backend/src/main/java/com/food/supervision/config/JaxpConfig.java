package com.food.supervision.config;

import javax.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

/**
 * JAXP XML解析配置
 * 解决Java 17中MyBatis DTD外部访问限制问题
 */
@Configuration
public class JaxpConfig {

    @PostConstruct
    public void init() {
        System.setProperty("javax.xml.accessExternalDTD", "all");
    }
}
