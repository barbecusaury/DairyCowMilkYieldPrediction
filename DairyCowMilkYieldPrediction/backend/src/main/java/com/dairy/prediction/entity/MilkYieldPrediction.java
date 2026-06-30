package com.dairy.prediction.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 产奶量预测实体类
 */
@Entity
@Table(name = "milk_yield_predictions")
public class MilkYieldPrediction {

    /**
     * 预测记录ID，主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的奶牛
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cow_id", nullable = false)
    private Cow cow;

    /**
     * 预测时间
     */
    @Column(name = "prediction_time", nullable = false)
    private LocalDateTime predictionTime;

    /**
     * 预测产奶量（公斤/天）
     */
    @Column(name = "predicted_milk_yield", nullable = false)
    private Double predictedMilkYield;

    /**
     * 实际产奶量（公斤/天），可为空
     */
    @Column(name = "actual_milk_yield")
    private Double actualMilkYield;

    /**
     * 误差率（（实际产奶量-预测产奶量）/ 预测产奶量）
     */
    @Column(name = "error_rate")
    private Double errorRate;

    /**
     * 状态（正常或需注意）
     */
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private PredictionStatus status;

    /**
     * 图片路径
     */
    @Column(name = "image_path")
    private String imagePath;

    public MilkYieldPrediction() {
    }

    /**
     * 预测状态枚举
     */
    public enum PredictionStatus {
        /**
         * 正常
         */
        NORMAL,
        
        /**
         * 需注意
         */
        ATTENTION
    }

    /**
     * 计算误差率
     */
    @PrePersist
    @PreUpdate
    public void calculateErrorRate() {
        if (actualMilkYield != null && predictedMilkYield != null && predictedMilkYield != 0) {
            errorRate = (actualMilkYield - predictedMilkYield) / predictedMilkYield;
            
            // 根据误差率确定状态，误差率绝对值大于10%则需注意
            if (Math.abs(errorRate) > 0.1) {
                status = PredictionStatus.ATTENTION;
            } else {
                status = PredictionStatus.NORMAL;
            }
        }
    }
    
    // 显式getter和setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cow getCow() {
        return cow;
    }

    public void setCow(Cow cow) {
        this.cow = cow;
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

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
} 
