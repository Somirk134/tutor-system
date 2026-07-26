package com.tutorlink;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * TutorLink 家教平台 Web 管理端后端服务启动类
 */
@SpringBootApplication
@MapperScan("com.tutorlink.mapper")
public class TutorlinkServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TutorlinkServerApplication.class, args);
        System.out.println("TutorLink 管理端后端启动成功：http://localhost:8080/api/admin");
    }
}
