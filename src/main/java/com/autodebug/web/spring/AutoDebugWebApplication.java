package com.autodebug.web.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.autodebug")
@ServletComponentScan(basePackages = "com.autodebug.web.servlet")
@EntityScan(basePackages = "com.autodebug.entity")
@EnableJpaRepositories(basePackages = "com.autodebug.repository")
public class AutoDebugWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoDebugWebApplication.class, args);
    }
}

