package ch.teko.onlineshopbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
@EnableConfigurationProperties
public class OnlineshopBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineshopBackendApplication.class, args);
    }

}
