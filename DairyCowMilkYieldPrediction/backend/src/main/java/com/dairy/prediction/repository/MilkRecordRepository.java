package com.dairy.prediction.repository;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.entity.MilkRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 奶牛产奶记录数据访问接口
 */
@Repository
public interface MilkRecordRepository extends JpaRepository<MilkRecord, Long> {

    /**
     * 查找指定奶牛的所有产奶记录
     * @param cow 奶牛对象
     * @return 产奶记录列表
     */
    List<MilkRecord> findByCow(Cow cow);

    /**
     * 查找指定奶牛的所有产奶记录并按日期降序排序
     * @param cow 奶牛对象
     * @return 产奶记录列表
     */
    List<MilkRecord> findByCowOrderByDateDesc(Cow cow);

    /**
     * 查找指定日期范围内的产奶记录
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 产奶记录列表
     */
    List<MilkRecord> findByDateBetweenOrderByDateDesc(LocalDate startDate, LocalDate endDate);

    /**
     * 查找指定奶牛在指定日期范围内的产奶记录
     * @param cow 奶牛对象
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 产奶记录列表
     */
    List<MilkRecord> findByCowAndDateBetween(Cow cow, LocalDate startDate, LocalDate endDate);

    /**
     * 查找指定日期的所有产奶记录
     * @param date 日期
     * @return 产奶记录列表
     */
    List<MilkRecord> findByDate(LocalDate date);

    /**
     * 计算指定奶牛在指定日期范围内的平均产奶量
     * @param cow 奶牛对象
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 平均产奶量
     */
    @Query("SELECT AVG(r.amount) FROM MilkRecord r WHERE r.cow = ?1 AND r.date BETWEEN ?2 AND ?3")
    Double calculateAverageYield(Cow cow, LocalDate startDate, LocalDate endDate);

    /**
     * 获取最近的产奶记录
     * @param limit 记录条数
     * @return 产奶记录列表
     */
    @Query(value = "SELECT r FROM MilkRecord r ORDER BY r.date DESC")
    List<MilkRecord> findRecentRecords(int limit);
} 