package com.foodmanager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.dto.DishDTO;
import com.foodmanager.model.Dish;
import com.foodmanager.model.DishCategory;

import java.util.List;

public interface DishService {
    /**
     * 获取所有分类
     */
    List<DishCategory> getAllCategories();

    /**
     * 新增分类
     */
    void addCategory(DishCategory category);

    /**
     * 删除分类
     */
    void deleteCategory(Long id);

    /**
     * 分页查询菜品
     */
    Page<DishDTO> getDishPage(int pageNum, int pageSize, Long categoryId);

    /**
     * 新增菜品
     */
    void addDish(Dish dish);

    /**
     * 修改菜品
     */
    void updateDish(Dish dish);

    /**
     * 删除菜品
     */
    void deleteDish(Long id);

    /**
     * 修改菜品售卖状态
     */
    void updateDishStatus(Long id, Integer status);

    /**
     * 根据ID获取菜品详情
     */
    Dish getDishById(Long id);
}
