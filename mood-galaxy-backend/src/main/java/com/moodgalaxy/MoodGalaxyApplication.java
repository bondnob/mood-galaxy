package com.moodgalaxy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.moodgalaxy.mapper")
public class MoodGalaxyApplication {
    public static void main(String[] args) {
        SpringApplication.run(MoodGalaxyApplication.class, args);
    }
}
