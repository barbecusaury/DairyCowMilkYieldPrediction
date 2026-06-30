package com.dairy.prediction.service.impl;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.entity.CowImage;
import com.dairy.prediction.repository.CowImageRepository;
import com.dairy.prediction.repository.CowRepository;
import com.dairy.prediction.service.CowImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 奶牛图像服务实现类
 */
@Service
public class CowImageServiceImpl implements CowImageService {

    @Value("${app.upload.dir:uploads/images}")
    private String uploadDir;

    @Autowired
    private CowImageRepository cowImageRepository;

    @Autowired
    private CowRepository cowRepository;

    @Override
    public CowImage saveImage(Cow cow, MultipartFile imageFile) throws Exception {
        // 确保上传目录存在
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // 创建唯一文件名
        String originalFilename = imageFile.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
        
        // 构建文件路径
        Path filePath = Paths.get(uploadDir, uniqueFilename);
        
        try {
            // 保存文件
            Files.write(filePath, imageFile.getBytes());
            
            // 创建图像记录
            CowImage cowImage = new CowImage(cow, filePath.toString());
            cowImage.setFileSize(imageFile.getSize());
            
            // 设置图像尺寸（此处可以使用图像处理库获取实际尺寸）
            // 为简化示例，这里直接设置默认值
            cowImage.setWidth(800);
            cowImage.setHeight(600);
            
            // 保存记录并返回
            return cowImageRepository.save(cowImage);
        } catch (IOException e) {
            throw new Exception("保存图像文件失败: " + e.getMessage());
        }
    }

    @Override
    public List<CowImage> getImagesByCow(Long cowId) {
        Optional<Cow> cowOpt = cowRepository.findById(cowId.toString());
        return cowOpt.map(cow -> cowImageRepository.findByCowOrderByUploadTimeDesc(cow))
                     .orElse(List.of());
    }

    @Override
    public Optional<CowImage> getLatestImageByCow(Long cowId) {
        Optional<Cow> cowOpt = cowRepository.findById(cowId.toString());
        if (cowOpt.isPresent()) {
            return cowImageRepository.findFirstByCowOrderByUploadTimeDesc(cowOpt.get());
        }
        return Optional.empty();
    }

    @Override
    public Optional<CowImage> getImageById(Long imageId) {
        return cowImageRepository.findById(imageId);
    }

    @Override
    public List<CowImage> getRecentImages(int limit) {
        return cowImageRepository.findRecentImages(limit);
    }

    @Override
    public boolean deleteImage(Long imageId) {
        Optional<CowImage> imageOpt = cowImageRepository.findById(imageId);
        if (imageOpt.isPresent()) {
            CowImage image = imageOpt.get();
            
            // 删除文件系统中的图像文件
            try {
                Path imagePath = Paths.get(image.getImagePath());
                Files.deleteIfExists(imagePath);
            } catch (IOException e) {
                // 文件删除失败但仍继续删除数据库记录
                System.err.println("删除图像文件失败: " + e.getMessage());
            }
            
            // 删除数据库记录
            cowImageRepository.delete(image);
            return true;
        }
        return false;
    }
} 