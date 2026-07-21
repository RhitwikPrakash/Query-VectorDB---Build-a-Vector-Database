package com.queryvectordb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class QueryVectorDbApplication {

    public static void main(String[] args) {
        SpringApplication.run(QueryVectorDbApplication.class, args);
    }
}
