package com.bahagroup.ads;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.bahagroup.ads.config.AppProperties;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class AdsAssistantApplication {

    public static void main(String[] args) {
        loadDotEnvIfPresent();
        normalizeDatabaseProperties();
        SpringApplication.run(AdsAssistantApplication.class, args);
    }

    private static void normalizeDatabaseProperties() {
        String dbUrl = System.getProperty("DB_URL");
        if (dbUrl == null || dbUrl.isBlank()) {
            dbUrl = System.getenv("DB_URL");
        }
        if (dbUrl != null && !dbUrl.isBlank()) {
            String fixed = dbUrl.trim();
            if (fixed.startsWith("postgres://")) {
                fixed = "jdbc:postgresql://" + fixed.substring("postgres://".length());
            } else if (fixed.startsWith("postgresql://")) {
                fixed = "jdbc:" + fixed;
            }
            System.setProperty("DB_URL", fixed);
            if (fixed.startsWith("jdbc:postgresql:")) {
                if (System.getProperty("DB_DRIVER") == null && System.getenv("DB_DRIVER") == null) {
                    System.setProperty("DB_DRIVER", "org.postgresql.Driver");
                }
                System.setProperty("spring.jpa.database-platform", "org.hibernate.dialect.PostgreSQLDialect");
            }
        }
    }

    /**
     * Tự động nạp file .env (ở thư mục hiện tại hoặc thư mục cha) nếu biến môi trường chưa được export.
     * Giúp người dùng chỉ cần tạo .env từ .env.example rồi chạy mvn spring-boot:run.
     */
    private static void loadDotEnvIfPresent() {
        List<Path> candidates = List.of(
                Path.of(".env"),
                Path.of("..", ".env")
        );
        for (Path path : candidates) {
            if (Files.isRegularFile(path)) {
                try {
                    for (String line : Files.readAllLines(path)) {
                        String trimmed = line.trim();
                        if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                            continue;
                        }
                        int idx = trimmed.indexOf('=');
                        if (idx <= 0) {
                            continue;
                        }
                        String key = trimmed.substring(0, idx).trim();
                        String value = trimmed.substring(idx + 1).trim();
                        if ((value.startsWith("\"") && value.endsWith("\""))
                                || (value.startsWith("'") && value.endsWith("'"))) {
                            value = value.substring(1, value.length() - 1);
                        }
                        if (System.getenv(key) == null && System.getProperty(key) == null && !value.isEmpty()) {
                            System.setProperty(key, value);
                        }
                    }
                    break;
                } catch (IOException ignored) {
                }
            }
        }
    }
}
