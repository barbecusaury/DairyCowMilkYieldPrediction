package com.dairy.prediction.service;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.entity.CowImage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

/**
 * 奶牛图像服务接口
 */
public interface CowImageService {

    /**
     * 保存奶牛图像
     * 
     * @param cow 奶牛对象
     * @param imageFile 图像文件
     * @return 保存的奶牛图像对象
     */
    CowImage saveImage(Cow cow, MultipartFile imageFile) throws Exception;
    
    /**
     * 获取指定奶牛的所有图像
     * 
     * @param cowId 奶牛ID
     * @return 奶牛图像列表
     */
    List<CowImage> getImagesByCow(Long cowId);
    
    /**
     * 获取指定奶牛的最新图像
     * 
     * @param cowId 奶牛ID
     * @return 最新的奶牛图像
     */
    Optional<CowImage> getLatestImageByCow(Long cowId);
    
    /**
     * 根据图像ID获取图像
     * 
     * @param imageId 图像ID
     * @return 奶牛图像对象
     */
    Optional<CowImage> getImageById(Long imageId);
    
    /**
     * 获取最近上传的图像
     * 
     * @param limit 限制数量
     * @return 图像列表
     */
    List<CowImage> getRecentImages(int limit);
    
    /**
     * 删除图像
     * 
     * @param imageId 图像ID
     * @return 是否删除成功
     */
    boolean deleteImage(Long imageId);
} 