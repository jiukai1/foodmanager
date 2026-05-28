package com.foodmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.dto.DishDTO;
import com.foodmanager.mapper.DishCategoryMapper;
import com.foodmanager.mapper.DishMapper;
import com.foodmanager.model.Dish;
import com.foodmanager.model.DishCategory;
import com.foodmanager.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {

    private final DishMapper dishMapper;
    private final DishCategoryMapper dishCategoryMapper;

    @Override
    public List<DishCategory> getAllCategories() {
        QueryWrapper<DishCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("sort_order");
        return dishCategoryMapper.selectList(queryWrapper);
    }

    @Override
    public void addCategory(DishCategory category) {
        dishCategoryMapper.insert(category);
    }

    @Override
    public void deleteCategory(Long id) {
        dishCategoryMapper.deleteById(id);
    }

    @Override
    public Page<DishDTO> getDishPage(int pageNum, int pageSize, Long categoryId) {
        Page<Dish> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Dish> queryWrapper = new QueryWrapper<>();
        if (categoryId != null && categoryId > 0) {
            queryWrapper.eq("category_id", categoryId);
        }
        queryWrapper.orderByDesc("create_time");
        Page<Dish> dishPage = dishMapper.selectPage(page, queryWrapper);

        // 转换为DTO
        Page<DishDTO> dtoPage = new Page<>(pageNum, pageSize);
        dtoPage.setTotal(dishPage.getTotal());
        dtoPage.setRecords(dishPage.getRecords().stream().map(dish -> {
            DishDTO dto = new DishDTO();
            dto.setId(dish.getId());
            dto.setName(dish.getName());
            dto.setCategoryId(dish.getCategoryId());
            dto.setPrice(dish.getPrice());
            dto.setImage(dish.getImage());
            dto.setDescription(dish.getDescription());
            dto.setStatus(dish.getStatus());
            
            // 获取分类名称
            DishCategory category = dishCategoryMapper.selectById(dish.getCategoryId());
            if (category != null) {
                dto.setCategoryName(category.getName());
            }
            return dto;
        }).collect(Collectors.toList()));
        return dtoPage;
    }

    @Override
    public void addDish(Dish dish) {
        dish.setCreateTime(LocalDateTime.now());
        dish.setStatus(1);
        dishMapper.insert(dish);
    }

    @Override
    public void updateDish(Dish dish) {
        dishMapper.updateById(dish);
    }

    @Override
    public void deleteDish(Long id) {
        dishMapper.deleteById(id);
    }

    @Override
    public void updateDishStatus(Long id, Integer status) {
        Dish dish = new Dish();
        dish.setId(id);
        dish.setStatus(status);
        dishMapper.updateById(dish);
    }

    @Override
    public Dish getDishById(Long id) {
        return dishMapper.selectById(id);
    }
}
