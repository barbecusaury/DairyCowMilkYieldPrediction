package com.dairy.prediction.controller;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.entity.CowImage;
import com.dairy.prediction.repository.CowRepository;
import com.dairy.prediction.service.CowImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 奶牛图像管理控制器
 */
@RestController
@RequestMapping("/api/cow-images")
@CrossOrigin
public class CowImageController {

    @Autowired
    private CowImageService cowImageService;

    @Autowired
    private CowRepository cowRepository;

    /**
     * 上传奶牛图像
     * 
     * @param cowId 奶牛ID
     * @param file 图像文件
     * @return 上传结果
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadImage(
            @RequestParam("cowId") Long cowId,
            @RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "请选择有效的图像文件");
            return ResponseEntity.badRequest().body(response);
        }
        
        Optional<Cow> cowOpt = cowRepository.findById(cowId.toString());
        if (cowOpt.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "找不到指定ID的奶牛");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        
        try {
            CowImage savedImage = cowImageService.saveImage(cowOpt.get(), file);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", savedImage.getId());
            response.put("cowId", cowId);
            response.put("imagePath", savedImage.getImagePath());
            response.put("uploadTime", savedImage.getUploadTime());
            response.put("fileSize", savedImage.getFileSize());
            response.put("status", savedImage.getStatus());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "图像上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取指定奶牛的所有图像
     * 
     * @param cowId 奶牛ID
     * @return 图像列表
     */
    @GetMapping("/cow/{cowId}")
    public ResponseEntity<?> getImagesByCow(@PathVariable Long cowId) {
        List<CowImage> images = cowImageService.getImagesByCow(cowId);
        
        List<Map<String, Object>> result = images.stream().map(image -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", image.getId());
            item.put("cowId", image.getCow().getCowId());
            item.put("imagePath", image.getImagePath());
            item.put("uploadTime", image.getUploadTime());
            item.put("width", image.getWidth());
            item.put("height", image.getHeight());
            item.put("fileSize", image.getFileSize());
            item.put("status", image.getStatus());
            return item;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取最新上传的图像
     * 
     * @param limit 数量限制
     * @return 图像列表
     */
    @GetMapping("/recent")
    public ResponseEntity<?> getRecentImages(@RequestParam(defaultValue = "10") int limit) {
        List<CowImage> images = cowImageService.getRecentImages(limit);
        
        List<Map<String, Object>> result = images.stream().map(image -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", image.getId());
            item.put("cowId", image.getCow().getCowId());
            item.put("imagePath", image.getImagePath());
            item.put("uploadTime", image.getUploadTime());
            item.put("status", image.getStatus());
            return item;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取指定奶牛的最新图像
     * 
     * @param cowId 奶牛ID
     * @return 图像信息
     */
    @GetMapping("/cow/{cowId}/latest")
    public ResponseEntity<?> getLatestImageByCow(@PathVariable Long cowId) {
        Optional<CowImage> imageOpt = cowImageService.getLatestImageByCow(cowId);
        
        if (imageOpt.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "未找到该奶牛的图像");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        
        CowImage image = imageOpt.get();
        Map<String, Object> result = new HashMap<>();
        result.put("id", image.getId());
        result.put("cowId", image.getCow().getCowId());
        result.put("imagePath", image.getImagePath());
        result.put("uploadTime", image.getUploadTime());
        result.put("width", image.getWidth());
        result.put("height", image.getHeight());
        result.put("fileSize", image.getFileSize());
        result.put("status", image.getStatus());
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 删除图像
     * 
     * @param imageId 图像ID
     * @return 删除结果
     */
    @DeleteMapping("/{imageId}")
    public ResponseEntity<?> deleteImage(@PathVariable Long imageId) {
        boolean deleted = cowImageService.deleteImage(imageId);
        
        if (deleted) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "图像已成功删除");
            return ResponseEntity.ok(response);
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("error", "未找到指定ID的图像");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}