package com.dairy.prediction.service.impl;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.repository.CowRepository;
import com.dairy.prediction.service.CowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 奶牛服务实现类
 */
@Service
public class CowServiceImpl implements CowService {

    private final CowRepository cowRepository;

    @Autowired
    public CowServiceImpl(CowRepository cowRepository) {
        this.cowRepository = cowRepository;
    }

    @Override
    public List<Cow> findAllCows() {
        return cowRepository.findAll();
    }

    @Override
    public Optional<Cow> findCowById(String cowId) {
        return cowRepository.findByCowId(cowId);
    }

    @Override
    @Transactional
    public Cow saveCow(Cow cow) {
        return cowRepository.save(cow);
    }

    @Override
    @Transactional
    public Cow updatePredictedMilkYield(String cowId, Double predictedMilkYield) {
        Cow cow = cowRepository.findByCowId(cowId)
                .orElseThrow(() -> new IllegalArgumentException("未找到ID为 " + cowId + " 的奶牛"));
        
        cow.setPredictedMilkYield(predictedMilkYield);
        return cowRepository.save(cow);
    }

    @Override
    @Transactional
    public Cow updateActualMilkYield(String cowId, Double actualMilkYield) {
        Cow cow = cowRepository.findByCowId(cowId)
                .orElseThrow(() -> new IllegalArgumentException("未找到ID为 " + cowId + " 的奶牛"));
        
        cow.setActualMilkYield(actualMilkYield);
        return cowRepository.save(cow);
    }

    @Override
    @Transactional
    public void deleteCow(String cowId) {
        cowRepository.findByCowId(cowId).ifPresent(cowRepository::delete);
    }
} 