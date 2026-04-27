package com.supermarket.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SupermarketManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(SupermarketManagementApplication.class, args);
    }

}
