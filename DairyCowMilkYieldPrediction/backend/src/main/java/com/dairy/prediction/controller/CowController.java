package com.dairy.prediction.controller;

import com.dairy.prediction.entity.Cow;
import com.dairy.prediction.service.CowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 奶牛控制器
 */
@RestController
@RequestMapping("/api/cows")
@CrossOrigin
public class CowController {

    private final CowService cowService;

    @Autowired
    public CowController(CowService cowService) {
        this.cowService = cowService;
    }

    /**
     * 获取所有奶牛列表
     * @return 奶牛列表
     */
    @GetMapping
    public ResponseEntity<List<Cow>> getAllCows() {
        return ResponseEntity.ok(cowService.findAllCows());
    }

    /**
     * 根据ID获取奶牛
     * @param cowId 奶牛ID
     * @return 奶牛信息
     */
    @GetMapping("/{cowId}")
    public ResponseEntity<Cow> getCowById(@PathVariable String cowId) {
        return cowService.findCowById(cowId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 创建或更新奶牛
     * @param cow 奶牛对象
     * @return 保存后的奶牛对象
     */
    @PostMapping
    public ResponseEntity<Cow> createCow(@RequestBody Cow cow) {
        return ResponseEntity.ok(cowService.saveCow(cow));
    }

    /**
     * 更新奶牛实际产奶量
     * @param cowId 奶牛ID
     * @param actualMilkYield 实际产奶量
     * @return 更新后的奶牛对象
     */
    @PutMapping("/{cowId}/actual-milk-yield")
    public ResponseEntity<Cow> updateActualMilkYield(
            @PathVariable String cowId,
            @RequestBody Double actualMilkYield) {
        return ResponseEntity.ok(cowService.updateActualMilkYield(cowId, actualMilkYield));
    }

    /**
     * 删除奶牛
     * @param cowId 奶牛ID
     * @return 无内容响应
     */
    @DeleteMapping("/{cowId}")
    public ResponseEntity<Void> deleteCow(@PathVariable String cowId) {
        cowService.deleteCow(cowId);
        return ResponseEntity.noContent().build();
    }
} 