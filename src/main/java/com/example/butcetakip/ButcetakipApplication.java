package com.example.butcetakip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ButcetakipApplication {

    public static void main(String[] args) {
        SpringApplication.run(ButcetakipApplication.class, args);
    }

}
