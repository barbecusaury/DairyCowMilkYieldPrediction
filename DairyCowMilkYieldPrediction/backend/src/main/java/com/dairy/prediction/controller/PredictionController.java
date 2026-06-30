package com.dairy.prediction.controller;

import com.dairy.prediction.dto.PredictionResponseDTO;
import com.dairy.prediction.service.PredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 产奶量预测控制器
 */
@RestController
@RequestMapping("/api")
@CrossOrigin
public class PredictionController {

    private final PredictionService predictionService;

    @Autowired
    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    /**
     * 上传图片并预测产奶量
     * @param cowId 奶牛ID
     * @param image 奶牛图片
     * @return 预测结果
     */
    @PostMapping("/predict")
    public ResponseEntity<PredictionResponseDTO> predictMilkYield(
            @RequestParam(value = "cowId", required = false) String cowId,
            @RequestParam("image") MultipartFile image) {
        try {
            if (cowId == null || cowId.isEmpty()) {
                // 如果未提供牛的ID，生成一个临时ID
                cowId = "HF-" + LocalDateTime.now().getYear() + "-" 
                      + String.format("%03d", (int) (Math.random() * 1000));
            }
            
            PredictionResponseDTO predictionResult = predictionService.predictMilkYield(cowId, image);
            return ResponseEntity.ok(predictionResult);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取最近的预测记录
     * @return 预测记录列表
     */
    @GetMapping("/predictions/recent")
    public ResponseEntity<List<PredictionResponseDTO>> getRecentPredictions() {
        // 默认返回最近10条记录
        return ResponseEntity.ok(predictionService.getRecentPredictions(10));
    }

    /**
     * 根据奶牛ID获取预测记录
     * @param cowId 奶牛ID
     * @return 预测记录列表
     */
    @GetMapping("/predictions/cow/{cowId}")
    public ResponseEntity<List<PredictionResponseDTO>> getPredictionsByCowId(
            @PathVariable String cowId) {
        return ResponseEntity.ok(predictionService.getPredictionsByCowId(cowId));
    }

    /**
     * 根据时间范围获取预测记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 预测记录列表
     */
    @GetMapping("/predictions/time-range")
    public ResponseEntity<List<PredictionResponseDTO>> getPredictionsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.ok(predictionService.getPredictionsByTimeRange(startTime, endTime));
    }

    /**
     * 获取指定ID的预测记录
     * @param predictionId 预测记录ID
     * @return 预测记录
     */
    @GetMapping("/predictions/{predictionId}")
    public ResponseEntity<PredictionResponseDTO> getPredictionById(
            @PathVariable Long predictionId) {
        try {
            return ResponseEntity.ok(predictionService.getPredictionById(predictionId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 更新预测记录的实际产奶量
     * @param predictionId 预测记录ID
     * @param actualMilkYield 实际产奶量
     * @return 更新后的预测记录
     */
    @PutMapping("/predictions/{predictionId}/actual-milk-yield")
    public ResponseEntity<PredictionResponseDTO> updateActualMilkYield(
            @PathVariable Long predictionId,
            @RequestBody Double actualMilkYield) {
        try {
            return ResponseEntity.ok(predictionService.updateActualMilkYield(predictionId, actualMilkYield));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
} 