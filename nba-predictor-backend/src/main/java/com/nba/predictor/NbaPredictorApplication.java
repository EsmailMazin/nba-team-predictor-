// Type your main Spring Boot application class here
package com.nba.predictor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NbaPredictorApplication {
    public static void main(String[] args) {
        SpringApplication.run(NbaPredictorApplication.class, args);
    }

}