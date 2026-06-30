package com.dairy.prediction.repository;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.entity.CowImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 奶牛图片数据访问接口
 */
@Repository
public interface CowImageRepository extends JpaRepository<CowImage, Long> {

    /**
     * 查找指定奶牛的所有图片
     * @param cow 奶牛对象
     * @return 图片列表
     */
    List<CowImage> findByCow(Cow cow);

    /**
     * 查找指定奶牛的所有图片并按上传时间降序排序
     * @param cow 奶牛对象
     * @return 图片列表
     */
    List<CowImage> findByCowOrderByUploadTimeDesc(Cow cow);

    /**
     * 查找指定奶牛的最新图片
     * @param cow 奶牛对象
     * @return 图片对象
     */
    Optional<CowImage> findFirstByCowOrderByUploadTimeDesc(Cow cow);

    /**
     * 根据图片路径查找图片
     * @param imagePath 图片路径
     * @return 图片对象
     */
    Optional<CowImage> findByImagePath(String imagePath);

    /**
     * 查找最近上传的图片
     * @param limit 数量限制
     * @return 图片列表
     */
    @Query(value = "SELECT ci FROM CowImage ci ORDER BY ci.uploadTime DESC")
    List<CowImage> findRecentImages(int limit);
} 