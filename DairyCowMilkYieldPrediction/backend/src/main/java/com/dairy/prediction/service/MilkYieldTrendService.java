package com.dairy.prediction.service;

import com.dairy.prediction.entity.MilkYieldTrend;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 奶牛产奶趋势服务接口
 */
public interface MilkYieldTrendService {

    /**
     * 获取指定奶牛的产奶趋势记录
     * 
     * @param cowId 奶牛ID
     * @return 趋势记录列表
     */
    List<MilkYieldTrend> getTrendsByCow(Long cowId);
    
    /**
     * 获取指定奶牛特定年月的趋势记录
     * 
     * @param cowId 奶牛ID
     * @param year 年份
     * @param month 月份
     * @return 趋势记录
     */
    Optional<MilkYieldTrend> getTrendByCowAndYearMonth(Long cowId, Integer year, Integer month);
    
    /**
     * 获取指定奶牛的最近趋势记录
     * 
     * @param cowId 奶牛ID
     * @param months 月数
     * @return 趋势记录列表
     */
    List<MilkYieldTrend> getRecentTrendsByCow(Long cowId, int months);
    
    /**
     * 计算并保存奶牛的月度产奶趋势
     * 
     * @param cowId 奶牛ID
     * @param year 年份
     * @param month 月份
     * @return 趋势记录
     */
    MilkYieldTrend calculateAndSaveTrend(Long cowId, Integer year, Integer month);
    
    /**
     * 获取农场所有奶牛的趋势统计
     * 
     * @param year 年份
     * @param month 月份
     * @return 趋势统计信息
     */
    Map<String, Integer> getFarmTrendStatistics(Integer year, Integer month);
    
    /**
     * 分析奶牛产量趋势并生成报告
     * 
     * @param cowId 奶牛ID
     * @param months 分析月数
     * @return 趋势分析结果
     */
    Map<String, Object> analyzeTrend(Long cowId, int months);
} 