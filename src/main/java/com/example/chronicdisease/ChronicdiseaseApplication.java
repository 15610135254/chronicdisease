package com.example.chronicdisease;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ChronicdiseaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChronicdiseaseApplication.class, args);
    }

}
