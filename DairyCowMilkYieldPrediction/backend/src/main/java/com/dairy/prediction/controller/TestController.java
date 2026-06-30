package com.dairy.prediction.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器，用于验证CORS是否正常工作
 */
@RestController
@RequestMapping("/api/test")
@CrossOrigin
public class TestController {

    /**
     * 简单的测试接口
     * @return 测试信息
     */
    @GetMapping("/ping")
    public Map<String, Object> ping() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "后端API正常工作");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
} 