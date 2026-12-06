package br.com.avesderapina.guilda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GuildaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GuildaApiApplication.class, args);
    }
}
