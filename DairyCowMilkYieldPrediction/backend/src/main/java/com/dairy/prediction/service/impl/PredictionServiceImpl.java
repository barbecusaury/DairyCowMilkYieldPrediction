package com.dairy.prediction.service.impl;

import com.dairy.prediction.dto.PredictionResponseDTO;
import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.entity.MilkYieldPrediction;
import com.dairy.prediction.entity.MilkYieldPrediction.PredictionStatus;
import com.dairy.prediction.repository.MilkYieldPredictionRepository;
import com.dairy.prediction.service.AIModelService;
import com.dairy.prediction.service.CowService;
import com.dairy.prediction.service.PredictionService;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 产奶量预测服务实现类
 */
@Service
public class PredictionServiceImpl implements PredictionService {

    private final AIModelService aiModelService;
    private final CowService cowService;
    private final MilkYieldPredictionRepository predictionRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Autowired
    public PredictionServiceImpl(
            AIModelService aiModelService,
            CowService cowService,
            MilkYieldPredictionRepository predictionRepository) {
        this.aiModelService = aiModelService;
        this.cowService = cowService;
        this.predictionRepository = predictionRepository;
    }

    @Override
    @Transactional
    public PredictionResponseDTO predictMilkYield(String cowId, MultipartFile imageFile) throws Exception {
        // 1. 保存上传的图片
        String imagePath = saveImage(imageFile);

        // 2. 调用AI模型服务获取预测结果
        Double predictedMilkYield = aiModelService.predictMilkYield(imageFile);

        // 3. 获取或创建奶牛记录
        Cow cow = cowService.findCowById(cowId)
                .orElseGet(() -> {
                    Cow newCow = new Cow();
                    newCow.setCowId(cowId);
                    return cowService.saveCow(newCow);
                });

        // 4. 更新奶牛的预测产奶量
        cow.setPredictedMilkYield(predictedMilkYield);
        cowService.saveCow(cow);

        // 5. 创建预测记录
        MilkYieldPrediction prediction = new MilkYieldPrediction();
        prediction.setCow(cow);
        prediction.setPredictionTime(LocalDateTime.now());
        prediction.setPredictedMilkYield(predictedMilkYield);
        prediction.setStatus(PredictionStatus.NORMAL); // 默认状态为正常
        prediction.setImagePath(imagePath);

        // 6. 保存预测记录并返回DTO
        prediction = predictionRepository.save(prediction);
        return convertToDTO(prediction);
    }

    @Override
    public List<PredictionResponseDTO> getRecentPredictions(int limit) {
        return predictionRepository.findRecentPredictions(limit).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PredictionResponseDTO> getPredictionsByCowId(String cowId) {
        Cow cow = cowService.findCowById(cowId)
                .orElseThrow(() -> new IllegalArgumentException("未找到ID为 " + cowId + " 的奶牛"));

        return predictionRepository.findByCowOrderByPredictionTimeDesc(cow).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PredictionResponseDTO> getPredictionsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return predictionRepository.findByPredictionTimeBetweenOrderByPredictionTimeDesc(startTime, endTime).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PredictionResponseDTO updateActualMilkYield(Long predictionId, Double actualMilkYield) {
        MilkYieldPrediction prediction = predictionRepository.findById(predictionId)
                .orElseThrow(() -> new IllegalArgumentException("未找到ID为 " + predictionId + " 的预测记录"));

        prediction.setActualMilkYield(actualMilkYield);
        prediction.calculateErrorRate(); // 计算误差率和状态

        // 更新奶牛的实际产奶量
        Cow cow = prediction.getCow();
        cow.setActualMilkYield(actualMilkYield);
        cowService.saveCow(cow);

        return convertToDTO(predictionRepository.save(prediction));
    }

    @Override
    public PredictionResponseDTO getPredictionById(Long predictionId) {
        MilkYieldPrediction prediction = predictionRepository.findById(predictionId)
                .orElseThrow(() -> new IllegalArgumentException("未找到ID为 " + predictionId + " 的预测记录"));

        return convertToDTO(prediction);
    }

    @Override
    public PredictionResponseDTO convertToDTO(MilkYieldPrediction prediction) {
        PredictionResponseDTO dto = new PredictionResponseDTO();
        dto.setId(prediction.getId());
        dto.setCowId(prediction.getCow().getCowId());
        dto.setPredictionTime(prediction.getPredictionTime());
        dto.setPredictedMilkYield(prediction.getPredictedMilkYield());
        dto.setActualMilkYield(prediction.getActualMilkYield());
        dto.setErrorRate(prediction.getErrorRate());
        dto.setStatus(prediction.getStatus());
        
        return dto;
    }

    /**
     * 保存上传的图片文件
     * @param imageFile 图片文件
     * @return 保存后的图片路径
     * @throws IOException 文件保存异常
     */
    private String saveImage(MultipartFile imageFile) throws IOException {
        // 创建上传目录
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 生成唯一文件名
        String fileExtension = FilenameUtils.getExtension(imageFile.getOriginalFilename());
        String fileName = UUID.randomUUID().toString() + "." + fileExtension;
        
        // 保存文件
        Path filePath = uploadPath.resolve(fileName);
        try (InputStream inputStream = imageFile.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }
        
        return filePath.toString();
    }
} 
