package com.palancawilson.geskitinfo_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação Spring Boot do GesKitInfo.
 * Sobe o contexto, expõe a API REST e executa as migrations Flyway no arranque.
 */
@SpringBootApplication
public class GeskitinfoBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(GeskitinfoBackendApplication.class, args);
    }

}
