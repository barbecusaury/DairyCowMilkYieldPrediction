package com.dairy.prediction.service.impl;

import com.dairy.prediction.service.AIModelService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Random;

/**
 * 模拟AI模型服务实现类
 * 用于在无法连接真实AI服务时提供测试数据
 */
@Service
@Primary
@ConditionalOnProperty(name = "ai.model.mock.enabled", havingValue = "true")
public class MockAIModelServiceImpl implements AIModelService {

    private final Random random = new Random();

    @Override
    public Double predictMilkYield(MultipartFile imageFile) {
        // 模拟AI处理延迟
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 返回模拟的预测结果：25-35之间的随机值，保留1位小数
        return Math.round((25.0 + random.nextDouble() * 10.0) * 10.0) / 10.0;
    }
} 