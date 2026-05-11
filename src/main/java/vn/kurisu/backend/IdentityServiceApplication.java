package vn.kurisu.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import vn.kurisu.backend.configuration.JwtProperties;
import vn.kurisu.backend.configuration.WebSocketProperties;

@SpringBootApplication
@EnableConfigurationProperties({JwtProperties.class, WebSocketProperties.class})
public class IdentityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IdentityServiceApplication.class, args);
    }
}