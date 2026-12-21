package br.com.cidadesbrasil;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
public class CidadesBrasilApplication {
    public static void main(String[] args) {
        String dbPath = System.getenv().getOrDefault("DB_PATH", "./data/cidades_brasil.db");
        File parent = new File(dbPath).getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        SpringApplication.run(CidadesBrasilApplication.class, args);
    }
}
