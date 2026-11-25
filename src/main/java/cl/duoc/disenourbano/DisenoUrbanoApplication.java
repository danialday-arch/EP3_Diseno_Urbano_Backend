package cl.duoc.disenourbano;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class DisenoUrbanoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DisenoUrbanoApplication.class, args);
    }
}
