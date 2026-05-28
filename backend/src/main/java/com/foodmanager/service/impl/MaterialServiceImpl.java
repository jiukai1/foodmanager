package com.foodmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.mapper.MaterialMapper;
import com.foodmanager.model.Material;
import com.foodmanager.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialServiceImpl implements MaterialService {

    private final MaterialMapper materialMapper;

    @Override
    public Page<Material> getMaterialPage(int pageNum, int pageSize) {
        Page<Material> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("expire_date");
        return materialMapper.selectPage(page, queryWrapper);
    }

    @Override
    public void addMaterial(Material material) {
        materialMapper.insert(material);
    }

    @Override
    public void updateMaterial(Material material) {
        materialMapper.updateById(material);
    }

    @Override
    public void deleteMaterial(Long id) {
        materialMapper.deleteById(id);
    }

    @Override
    public List<Material> getExpiringMaterials() {
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        LocalDate today = LocalDate.now();
        LocalDate warningDate = today.plusDays(7);
        queryWrapper.le("expire_date", warningDate).ge("expire_date", today);
        return materialMapper.selectList(queryWrapper);
    }
}
