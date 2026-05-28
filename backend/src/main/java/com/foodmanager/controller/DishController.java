package com.foodmanager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodmanager.common.Result;
import com.foodmanager.dto.DishDTO;
import com.foodmanager.model.Dish;
import com.foodmanager.model.DishCategory;
import com.foodmanager.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dish")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;

    @GetMapping("/category/list")
    public Result<List<DishCategory>> getCategoryList() {
        List<DishCategory> categories = dishService.getAllCategories();
        return Result.success(categories);
    }

    @PostMapping("/category")
    public Result<String> addCategory(@RequestBody DishCategory category) {
        dishService.addCategory(category);
        return Result.success("分类添加成功");
    }

    @DeleteMapping("/category/{id}")
    public Result<String> deleteCategory(@PathVariable Long id) {
        dishService.deleteCategory(id);
        return Result.success("分类删除成功");
    }

    @GetMapping("/page")
    public Result<Page<DishDTO>> getDishPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId) {
        Page<DishDTO> page = dishService.getDishPage(pageNum, pageSize, categoryId);
        return Result.success(page);
    }

    @PostMapping
    public Result<String> addDish(@RequestBody Dish dish) {
        dishService.addDish(dish);
        return Result.success("菜品添加成功");
    }

    @PutMapping
    public Result<String> updateDish(@RequestBody Dish dish) {
        dishService.updateDish(dish);
        return Result.success("菜品更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteDish(@PathVariable Long id) {
        dishService.deleteDish(id);
        return Result.success("菜品删除成功");
    }

    @PutMapping("/status/{id}/{status}")
    public Result<String> updateDishStatus(@PathVariable Long id, @PathVariable Integer status) {
        dishService.updateDishStatus(id, status);
        return Result.success("菜品状态更新成功");
    }

    @GetMapping("/{id}")
    public Result<Dish> getDishById(@PathVariable Long id) {
        Dish dish = dishService.getDishById(id);
        return Result.success(dish);
    }
}
