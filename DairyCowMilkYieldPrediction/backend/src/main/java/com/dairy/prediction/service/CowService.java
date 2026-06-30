package com.dairy.prediction.service;

import com.dairy.prediction.entity.Cow;

import java.util.List;
import java.util.Optional;

/**
 * 奶牛服务接口
 */
public interface CowService {

    /**
     * 查找所有奶牛
     * @return 奶牛列表
     */
    List<Cow> findAllCows();

    /**
     * 根据ID查找奶牛
     * @param cowId 奶牛ID
     * @return 奶牛对象
     */
    Optional<Cow> findCowById(String cowId);

    /**
     * 保存或更新奶牛信息
     * @param cow 奶牛对象
     * @return 保存后的奶牛对象
     */
    Cow saveCow(Cow cow);

    /**
     * 更新奶牛的产奶量预测
     * @param cowId 奶牛ID
     * @param predictedMilkYield 预测产奶量
     * @return 更新后的奶牛对象
     */
    Cow updatePredictedMilkYield(String cowId, Double predictedMilkYield);

    /**
     * 更新奶牛的实际产奶量
     * @param cowId 奶牛ID
     * @param actualMilkYield 实际产奶量
     * @return 更新后的奶牛对象
     */
    Cow updateActualMilkYield(String cowId, Double actualMilkYield);

    /**
     * 删除奶牛
     * @param cowId 奶牛ID
     */
    void deleteCow(String cowId);
} 