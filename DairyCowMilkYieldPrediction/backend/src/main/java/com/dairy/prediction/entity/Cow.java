package com.dairy.prediction.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 奶牛实体类，修改为包含显式的getter和setter方法
 */
@Entity
@Table(name = "cows")
public class Cow {

    /**
     * 奶牛ID，主键
     */
    @Id
    @Column(name = "cow_id", length = 20)
    private String cowId;

    /**
     * 预测产奶量（公斤/天）
     */
    @Column(name = "predicted_milk_yield")
    private Double predictedMilkYield;

    /**
     * 实际产奶量（公斤/天），可为空
     */
    @Column(name = "actual_milk_yield")
    private Double actualMilkYield;

    /**
     * 该奶牛的预测记录
     */
    @JsonIgnore
    @OneToMany(mappedBy = "cow", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MilkYieldPrediction> predictions = new ArrayList<>();

    public Cow() {
    }
    
    // 显式getter和setter方法
    public String getCowId() {
        return cowId;
    }
    
    public void setCowId(String cowId) {
        this.cowId = cowId;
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
    
    public List<MilkYieldPrediction> getPredictions() {
        return predictions;
    }
    
    public void setPredictions(List<MilkYieldPrediction> predictions) {
        this.predictions = predictions;
    }
} 
