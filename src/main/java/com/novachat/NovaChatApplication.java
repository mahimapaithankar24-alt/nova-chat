package com.novachat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class NovaChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(NovaChatApplication.class, args);
    }
}
