package com.dairy.prediction.repository;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.entity.MilkYieldPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 产奶量预测数据访问接口
 */
@Repository
public interface MilkYieldPredictionRepository extends JpaRepository<MilkYieldPrediction, Long> {

    /**
     * 查找指定奶牛的所有预测记录
     * @param cow 奶牛对象
     * @return 预测记录列表
     */
    List<MilkYieldPrediction> findByCow(Cow cow);

    /**
     * 查找指定奶牛的所有预测记录并按预测时间降序排序
     * @param cow 奶牛对象
     * @return 预测记录列表
     */
    List<MilkYieldPrediction> findByCowOrderByPredictionTimeDesc(Cow cow);

    /**
     * 查找最近的预测记录
     * @param limit 记录条数
     * @return 预测记录列表
     */
    @Query(value = "SELECT p FROM MilkYieldPrediction p ORDER BY p.predictionTime DESC")
    List<MilkYieldPrediction> findRecentPredictions(int limit);

    /**
     * 查找指定时间范围内的预测记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 预测记录列表
     */
    List<MilkYieldPrediction> findByPredictionTimeBetweenOrderByPredictionTimeDesc(
            LocalDateTime startTime, LocalDateTime endTime);
} 