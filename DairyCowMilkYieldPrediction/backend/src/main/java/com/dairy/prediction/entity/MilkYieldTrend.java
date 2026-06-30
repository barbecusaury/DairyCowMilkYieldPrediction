package com.dairy.prediction.entity;

import javax.persistence.*;

/**
 * 产奶趋势实体类
 */
@Entity
@Table(name = "milk_yield_trends")
public class MilkYieldTrend {

    /**
     * 趋势记录ID，主键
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
     * 月份（1-12）
     */
    @Column(name = "month", nullable = false)
    private Integer month;

    /**
     * 年份
     */
    @Column(name = "year", nullable = false)
    private Integer year;

    /**
     * 月平均产奶量（升/天）
     */
    @Column(name = "average_yield", nullable = false)
    private Double averageYield;

    /**
     * 趋势类型（上升/下降/稳定）
     */
    @Column(name = "trend_type", length = 20)
    private String trendType;

    /**
     * 相比上月变化率（百分比）
     */
    @Column(name = "change_rate")
    private Double changeRate;

    public MilkYieldTrend() {
    }

    /**
     * 计算趋势类型和变化率
     * @param previousYield 上个月的平均产奶量
     */
    public void calculateTrend(Double previousYield) {
        if (previousYield == null || previousYield == 0) {
            this.trendType = "STABLE";
            this.changeRate = 0.0;
            return;
        }

        this.changeRate = (this.averageYield - previousYield) / previousYield;
        
        if (Math.abs(this.changeRate) < 0.05) {
            this.trendType = "STABLE";
        } else if (this.changeRate > 0) {
            this.trendType = "INCREASING";
        } else {
            this.trendType = "DECREASING";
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

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Double getAverageYield() {
        return averageYield;
    }

    public void setAverageYield(Double averageYield) {
        this.averageYield = averageYield;
    }

    public String getTrendType() {
        return trendType;
    }

    public void setTrendType(String trendType) {
        this.trendType = trendType;
    }

    public Double getChangeRate() {
        return changeRate;
    }

    public void setChangeRate(Double changeRate) {
        this.changeRate = changeRate;
    }
} 
