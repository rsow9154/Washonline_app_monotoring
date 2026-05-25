package com.washonline;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WashOnlineApplication {
    public static void main(String[] args) {
        SpringApplication.run(WashOnlineApplication.class, args);
    }
}
