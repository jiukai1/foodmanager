package com.foodmanager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.common.Result;
import com.foodmanager.model.Material;
import com.foodmanager.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/material")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping("/page")
    public Result<Page<Material>> getMaterialPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<Material> page = materialService.getMaterialPage(pageNum, pageSize);
        return Result.success(page);
    }

    @PostMapping
    public Result<String> addMaterial(@RequestBody Material material) {
        materialService.addMaterial(material);
        return Result.success("原料添加成功");
    }

    @PutMapping
    public Result<String> updateMaterial(@RequestBody Material material) {
        materialService.updateMaterial(material);
        return Result.success("原料更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteMaterial(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return Result.success("原料删除成功");
    }

    @GetMapping("/expiring")
    public Result<List<Material>> getExpiringMaterials() {
        List<Material> materials = materialService.getExpiringMaterials();
        return Result.success(materials);
    }
}
