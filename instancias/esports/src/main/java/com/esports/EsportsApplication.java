package com.esports;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.esports", "com.convoca.framework"})
@EntityScan(basePackages = {"com.convoca.framework.domain", "com.esports.domain"})
@EnableJpaRepositories(basePackages = {
        "com.convoca.framework.repository",
        "com.esports.repository"
})
public class EsportsApplication {

    public static void main(String[] args) {
        SpringApplication.run(EsportsApplication.class, args);
    }
}
