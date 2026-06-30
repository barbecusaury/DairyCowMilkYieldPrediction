package com.dairy.prediction.service.impl;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.entity.MilkRecord;
import com.dairy.prediction.entity.MilkYieldTrend;
import com.dairy.prediction.repository.CowRepository;
import com.dairy.prediction.repository.MilkRecordRepository;
import com.dairy.prediction.repository.MilkYieldTrendRepository;
import com.dairy.prediction.service.MilkYieldTrendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 奶牛产奶趋势服务实现类
 */
@Service
public class MilkYieldTrendServiceImpl implements MilkYieldTrendService {

    @Autowired
    private MilkYieldTrendRepository trendRepository;

    @Autowired
    private CowRepository cowRepository;

    @Autowired
    private MilkRecordRepository milkRecordRepository;

    @Override
    public List<MilkYieldTrend> getTrendsByCow(Long cowId) {
        Optional<Cow> cowOpt = cowRepository.findById(cowId.toString());
        return cowOpt.map(trendRepository::findByCow).orElse(List.of());
    }

    @Override
    public Optional<MilkYieldTrend> getTrendByCowAndYearMonth(Long cowId, Integer year, Integer month) {
        Optional<Cow> cowOpt = cowRepository.findById(cowId.toString());
        return cowOpt.flatMap(cow -> trendRepository.findByCowAndYearAndMonth(cow, year, month));
    }

    @Override
    public List<MilkYieldTrend> getRecentTrendsByCow(Long cowId, int months) {
        Optional<Cow> cowOpt = cowRepository.findById(cowId.toString());
        return cowOpt.map(cow -> {
            List<MilkYieldTrend> trends = trendRepository.findRecentTrendsByCow(cow, months);
            // 手动限制结果数量
            return trends.stream().limit(months).collect(Collectors.toList());
        }).orElse(List.of());
    }

    @Override
    public MilkYieldTrend calculateAndSaveTrend(Long cowId, Integer year, Integer month) {
        Optional<Cow> cowOpt = cowRepository.findById(cowId.toString());
        if (cowOpt.isEmpty()) {
            throw new IllegalArgumentException("奶牛不存在: " + cowId);
        }

        Cow cow = cowOpt.get();

        // 检查是否已存在该月的趋势记录
        Optional<MilkYieldTrend> existingTrend = trendRepository.findByCowAndYearAndMonth(cow, year, month);
        if (existingTrend.isPresent()) {
            return existingTrend.get();
        }

        // 获取指定月份的产奶记录
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        
        List<MilkRecord> monthRecords = milkRecordRepository.findByCowAndDateBetween(
                cow, startDate, endDate);

        // 计算月平均产奶量
        double averageYield = 0;
        if (!monthRecords.isEmpty()) {
            averageYield = monthRecords.stream()
                    .mapToDouble(MilkRecord::getAmount)
                    .average()
                    .orElse(0);
        }

        // 获取上个月的趋势记录，用于计算变化率
        YearMonth prevYearMonth = yearMonth.minusMonths(1);
        Optional<MilkYieldTrend> prevTrend = trendRepository.findByCowAndYearAndMonth(
                cow, prevYearMonth.getYear(), prevYearMonth.getMonthValue());

        // 创建新的趋势记录
        MilkYieldTrend newTrend = new MilkYieldTrend();
        newTrend.setCow(cow);
        newTrend.setYear(year);
        newTrend.setMonth(month);
        newTrend.setAverageYield(averageYield);

        // 如果存在上个月的数据，计算趋势变化
        if (prevTrend.isPresent()) {
            Double prevAverageYield = prevTrend.get().getAverageYield();
            newTrend.calculateTrend(prevAverageYield);
        } else {
            // 没有上月数据，设为稳定趋势
            newTrend.calculateTrend(null);
        }

        // 保存并返回
        return trendRepository.save(newTrend);
    }

    @Override
    public Map<String, Integer> getFarmTrendStatistics(Integer year, Integer month) {
        Map<String, Integer> statistics = new HashMap<>();
        
        // 统计趋势上升的奶牛数量
        Integer increasingCount = trendRepository.countCowsWithIncreasingTrend(year, month);
        statistics.put("increasingCount", increasingCount);
        
        // 可以添加更多统计指标
        
        return statistics;
    }

    @Override
    public Map<String, Object> analyzeTrend(Long cowId, int months) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<Cow> cowOpt = cowRepository.findById(cowId.toString());
        if (cowOpt.isEmpty()) {
            result.put("error", "奶牛不存在: " + cowId);
            return result;
        }
        
        Cow cow = cowOpt.get();
        List<MilkYieldTrend> trends = trendRepository.findRecentTrendsByCow(cow, months);
        
        if (trends.isEmpty()) {
            result.put("error", "没有足够的历史数据进行分析");
            return result;
        }
        
        // 分析趋势数据
        double avgYield = trends.stream()
                .mapToDouble(MilkYieldTrend::getAverageYield)
                .average()
                .orElse(0);
                
        double maxYield = trends.stream()
                .mapToDouble(MilkYieldTrend::getAverageYield)
                .max()
                .orElse(0);
                
        double minYield = trends.stream()
                .mapToDouble(MilkYieldTrend::getAverageYield)
                .min()
                .orElse(0);
        
        // 计算趋势
        String overallTrend = "稳定";
        if (trends.size() >= 2) {
            MilkYieldTrend latest = trends.get(0);
            MilkYieldTrend oldest = trends.get(trends.size() - 1);
            
            double change = latest.getAverageYield() - oldest.getAverageYield();
            if (Math.abs(change) < 0.05 * oldest.getAverageYield()) {
                overallTrend = "稳定";
            } else if (change > 0) {
                overallTrend = "上升";
            } else {
                overallTrend = "下降";
            }
        }
        
        // 构建结果
        result.put("cowId", cowId);
        result.put("averageYield", avgYield);
        result.put("maxYield", maxYield);
        result.put("minYield", minYield);
        result.put("overallTrend", overallTrend);
        result.put("dataPoints", trends.size());
        result.put("monthlyData", trends.stream()
                .map(t -> {
                    Map<String, Object> point = new HashMap<>();
                    point.put("year", t.getYear());
                    point.put("month", t.getMonth());
                    point.put("yield", t.getAverageYield());
                    point.put("trend", t.getTrendType());
                    return point;
                })
                .collect(Collectors.toList()));
        
        return result;
    }
}