package com.dairy.prediction.repository;

import com.dairy.prediction.entity.Cow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 奶牛数据访问接口
 */
@Repository
public interface CowRepository extends JpaRepository<Cow, String> {

    /**
     * 根据奶牛ID查找奶牛
     * @param cowId 奶牛ID
     * @return 奶牛对象
     */
    Optional<Cow> findByCowId(String cowId);
} 