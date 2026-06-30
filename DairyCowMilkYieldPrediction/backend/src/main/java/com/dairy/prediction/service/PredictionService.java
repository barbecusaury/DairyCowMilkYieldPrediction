package com.dairy.prediction.service;

import com.dairy.prediction.dto.PredictionResponseDTO;
import com.dairy.prediction.entity.MilkYieldPrediction;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 产奶量预测服务接口
 */
public interface PredictionService {

    /**
     * 使用图片预测奶牛产奶量
     * @param cowId 奶牛ID
     * @param imageFile 奶牛图片
     * @return 预测结果DTO
     * @throws Exception 预测过程中可能出现的异常
     */
    PredictionResponseDTO predictMilkYield(String cowId, MultipartFile imageFile) throws Exception;

    /**
     * 获取最近的预测记录
     * @param limit 记录条数限制
     * @return 预测记录DTO列表
     */
    List<PredictionResponseDTO> getRecentPredictions(int limit);

    /**
     * 获取指定奶牛的预测记录
     * @param cowId 奶牛ID
     * @return 预测记录DTO列表
     */
    List<PredictionResponseDTO> getPredictionsByCowId(String cowId);

    /**
     * 获取指定时间范围内的预测记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 预测记录DTO列表
     */
    List<PredictionResponseDTO> getPredictionsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 更新预测记录的实际产奶量
     * @param predictionId 预测记录ID
     * @param actualMilkYield 实际产奶量
     * @return 更新后的预测记录DTO
     */
    PredictionResponseDTO updateActualMilkYield(Long predictionId, Double actualMilkYield);

    /**
     * 获取指定ID的预测记录
     * @param predictionId 预测记录ID
     * @return 预测记录DTO
     */
    PredictionResponseDTO getPredictionById(Long predictionId);

    /**
     * 将预测实体对象转换为DTO
     * @param prediction 预测实体对象
     * @return 预测DTO
     */
    PredictionResponseDTO convertToDTO(MilkYieldPrediction prediction);
} 