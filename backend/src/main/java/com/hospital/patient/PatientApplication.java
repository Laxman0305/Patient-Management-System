package com.hospital.patient;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PatientApplication {
    public static void main(String[] args) {
        configureDatasourceFromDatabaseUrl();
        SpringApplication.run(PatientApplication.class, args);
    }

    /**
     * Converts a cloud-style DATABASE_URL (postgres:// or postgresql://) into
     * Spring Boot datasource properties unless an explicit JDBC URL is already set.
     */
    static void configureDatasourceFromDatabaseUrl() {
        if (hasText(System.getProperty("spring.datasource.url")) || hasText(System.getenv("SPRING_DATASOURCE_URL"))) {
            return;
        }
        String databaseUrl = System.getenv("DATABASE_URL");
        if (!hasText(databaseUrl)) {
            return;
        }
        String trimmed = databaseUrl.trim();
        if (trimmed.startsWith("jdbc:")) {
            System.setProperty("spring.datasource.url", trimmed);
            return;
        }
        if (!trimmed.startsWith("postgres://") && !trimmed.startsWith("postgresql://")) {
            return;
        }

        URI uri = URI.create(trimmed.replaceFirst("^postgres://", "postgresql://"));
        String host = uri.getHost();
        if (!hasText(host)) {
            return;
        }
        int port = uri.getPort() > 0 ? uri.getPort() : 5432;
        String path = uri.getRawPath();
        String dbName = (path == null || path.length() <= 1) ? "postgres" : path.substring(1);

        StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://")
                .append(host)
                .append(":")
                .append(port)
                .append("/")
                .append(dbName);
        if (hasText(uri.getRawQuery())) {
            jdbcUrl.append("?").append(uri.getRawQuery());
        }
        System.setProperty("spring.datasource.url", jdbcUrl.toString());

        String rawUserInfo = uri.getRawUserInfo();
        if (hasText(rawUserInfo)) {
            int sep = rawUserInfo.indexOf(':');
            String user = sep >= 0 ? rawUserInfo.substring(0, sep) : rawUserInfo;
            String pass = sep >= 0 ? rawUserInfo.substring(sep + 1) : "";
            if (!hasText(System.getenv("SPRING_DATASOURCE_USERNAME")) && !hasText(System.getProperty("spring.datasource.username"))) {
                System.setProperty("spring.datasource.username", URLDecoder.decode(user, StandardCharsets.UTF_8));
            }
            if (!hasText(System.getenv("SPRING_DATASOURCE_PASSWORD")) && !hasText(System.getProperty("spring.datasource.password"))) {
                System.setProperty("spring.datasource.password", URLDecoder.decode(pass, StandardCharsets.UTF_8));
            }
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
