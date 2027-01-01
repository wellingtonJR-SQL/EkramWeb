package br.com.ekram;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Inicia o EKRAM Web. Endereço padrão: http://localhost:8080 */
@SpringBootApplication
public class EkramWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(EkramWebApplication.class, args);
    }
}
