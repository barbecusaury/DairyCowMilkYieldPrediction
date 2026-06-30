package com.dairy.prediction.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * AI模型服务接口
 * 负责与AI模型交互，获取奶牛产奶量预测结果
 */
public interface AIModelService {

    /**
     * 使用AI模型预测奶牛产奶量
     * @param imageFile 奶牛图片文件
     * @return 预测的产奶量（公斤/天）
     * @throws Exception 预测过程中出现的异常
     */
    Double predictMilkYield(MultipartFile imageFile) throws Exception;
} 