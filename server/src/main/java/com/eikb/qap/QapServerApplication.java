package com.eikb.qap;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@EnableAsync
@MapperScan("com.eikb.qap.mapper")
@SpringBootApplication(exclude = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration.class
})
public class QapServerApplication {
    public static void main(String[] args) {
        loadDotEnv();
        SpringApplication.run(QapServerApplication.class, args);
    }

    private static void loadDotEnv() {
        Path dotEnv = Paths.get(".env");
        if (!Files.exists(dotEnv)) {
            dotEnv = Paths.get(System.getProperty("user.dir")).resolve(".env");
        }
        if (!Files.exists(dotEnv)) {
            dotEnv = Paths.get(System.getProperty("user.dir")).getParent().resolve(".env");
        }
        if (!Files.exists(dotEnv)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(dotEnv)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                int eq = trimmed.indexOf('=');
                if (eq < 0) continue;
                String key = trimmed.substring(0, eq).trim();
                String value = trimmed.substring(eq + 1).trim();
                if (System.getenv(key) == null) {
                    System.setProperty(key, value);
                }
            }
            System.out.println("[dotenv] Loaded from " + dotEnv.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("[dotenv] Failed to load .env: " + e.getMessage());
        }
    }
}
