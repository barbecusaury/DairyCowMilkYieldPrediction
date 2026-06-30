package com.dairy.prediction.dto;

import com.dairy.prediction.entity.MilkYieldPrediction.PredictionStatus;

import java.time.LocalDateTime;

/**
 * 预测响应数据传输对象
 */
public class PredictionResponseDTO {
    
    /**
     * 预测记录ID
     */
    private Long id;
    
    /**
     * 奶牛ID
     */
    private String cowId;
    
    /**
     * 预测时间
     */
    private LocalDateTime predictionTime;
    
    /**
     * 预测产奶量（公斤/天）
     */
    private Double predictedMilkYield;
    
    /**
     * 实际产奶量（公斤/天）
     */
    private Double actualMilkYield;
    
    /**
     * 误差率
     */
    private Double errorRate;
    
    /**
     * 状态（正常/需注意）
     */
    private PredictionStatus status;
    
    /**
     * 准确率百分比值（用于前端显示）
     */
    private Integer accuracyPercentage;

    public PredictionResponseDTO() {
    }
    
    /**
     * 计算准确率百分比
     * @return 准确率百分比
     */
    public Integer getAccuracyPercentage() {
        if (errorRate == null) {
            return 95; // 默认准确率
        }
        
        // 误差率转为准确率：100 - abs(误差率*100)
        // 限制在0-100范围内
        int accuracy = (int) (100 - Math.abs(errorRate * 100));
        return Math.max(0, Math.min(100, accuracy));
    }
    
    public void setAccuracyPercentage(Integer accuracyPercentage) {
        this.accuracyPercentage = accuracyPercentage;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCowId() {
        return cowId;
    }
    
    public void setCowId(String cowId) {
        this.cowId = cowId;
    }
    
    public LocalDateTime getPredictionTime() {
        return predictionTime;
    }
    
    public void setPredictionTime(LocalDateTime predictionTime) {
        this.predictionTime = predictionTime;
    }
    
    public Double getPredictedMilkYield() {
        return predictedMilkYield;
    }
    
    public void setPredictedMilkYield(Double predictedMilkYield) {
        this.predictedMilkYield = predictedMilkYield;
    }
    
    public Double getActualMilkYield() {
        return actualMilkYield;
    }
    
    public void setActualMilkYield(Double actualMilkYield) {
        this.actualMilkYield = actualMilkYield;
    }
    
    public Double getErrorRate() {
        return errorRate;
    }
    
    public void setErrorRate(Double errorRate) {
        this.errorRate = errorRate;
    }
    
    public PredictionStatus getStatus() {
        return status;
    }
    
    public void setStatus(PredictionStatus status) {
        this.status = status;
    }
} 
