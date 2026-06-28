package com.securebank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class SecureBankApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecureBankApiApplication.class, args);
    }
}
