package com.food.supervision;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 临期食品监管平台启动类
 */
@SpringBootApplication
@MapperScan("com.food.supervision.mapper")
public class FoodSupervisionApplication {

    static {
        System.setProperty("javax.xml.accessExternalDTD", "all");
        System.setProperty("javax.xml.accessExternalSchema", "all");
        System.setProperty("javax.xml.accessExternalStylesheet", "all");
    }

    public static void main(String[] args) {
        SpringApplication.run(FoodSupervisionApplication.class, args);
    }
}
