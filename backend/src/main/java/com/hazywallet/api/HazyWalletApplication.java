package com.hazywallet.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class HazyWalletApplication {
    public static void main(String[] args) {
        SpringApplication.run(HazyWalletApplication.class, args);
    }
}
