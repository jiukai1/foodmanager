package com.foodmanager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.model.Material;

import java.util.List;

public interface MaterialService {
    /**
     * 分页查询原料
     */
    Page<Material> getMaterialPage(int pageNum, int pageSize);

    /**
     * 新增原料
     */
    void addMaterial(Material material);

    /**
     * 修改原料
     */
    void updateMaterial(Material material);

    /**
     * 删除原料
     */
    void deleteMaterial(Long id);

    /**
     * 获取即将过期的原料
     */
    List<Material> getExpiringMaterials();
}
