package com.foodmanager;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.foodmanager.mapper")
public class FoodManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodManagerApplication.class, args);
    }

}
