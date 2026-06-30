package com.dairy.prediction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 奶牛产奶预测系统应用程序入口类
 */
@SpringBootApplication
public class PredictionApplication {

    public static void main(String[] args) {
        SpringApplication.run(PredictionApplication.class, args);
        System.out.println("奶牛产奶预测系统启动成功");
        
    }
} 