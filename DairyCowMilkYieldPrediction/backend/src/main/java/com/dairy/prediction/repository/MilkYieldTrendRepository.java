package com.dairy.prediction.repository;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.entity.MilkYieldTrend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 产奶趋势数据访问接口
 */
@Repository
public interface MilkYieldTrendRepository extends JpaRepository<MilkYieldTrend, Long> {

    /**
     * 查找指定奶牛的所有趋势数据
     * @param cow 奶牛对象
     * @return 趋势数据列表
     */
    List<MilkYieldTrend> findByCow(Cow cow);

    /**
     * 查找指定奶牛的趋势数据按年月排序
     * @param cow 奶牛对象
     * @return 趋势数据列表
     */
    @Query("SELECT t FROM MilkYieldTrend t WHERE t.cow = ?1 ORDER BY t.year DESC, t.month DESC")
    List<MilkYieldTrend> findByCowOrderByYearMonthDesc(Cow cow);

    /**
     * 获取指定奶牛指定年月的趋势数据
     * @param cow 奶牛对象
     * @param year 年份
     * @param month 月份
     * @return 趋势数据对象
     */
    Optional<MilkYieldTrend> findByCowAndYearAndMonth(Cow cow, Integer year, Integer month);

    /**
     * 获取指定奶牛最近几个月的趋势数据
     * @param cow 奶牛对象
     * @param limit 数量限制
     * @return 趋势数据列表
     */
    @Query("SELECT t FROM MilkYieldTrend t WHERE t.cow = ?1 ORDER BY t.year DESC, t.month DESC")
    List<MilkYieldTrend> findRecentTrendsByCow(Cow cow, int limit);

    /**
     * 获取最近一段时间所有奶牛产奶量上升的奶牛数量
     * @return 奶牛数量
     */
    @Query(value = "SELECT COUNT(DISTINCT t.cow) FROM MilkYieldTrend t WHERE t.trendType = 'INCREASING' AND t.year = ?1 AND t.month = ?2")
    Integer countCowsWithIncreasingTrend(Integer year, Integer month);

    /**
     * 获取指定奶牛最近6个月的趋势数据
     */
    @Query(value = "SELECT t FROM MilkYieldTrend t WHERE t.cow = ?1 " +
           "AND (t.year > ?2 OR (t.year = ?2 AND t.month >= ?3)) " +
           "ORDER BY t.year DESC, t.month DESC")
    List<MilkYieldTrend> findLast6MonthsByCow(Cow cow, int startYear, int startMonth);
} 