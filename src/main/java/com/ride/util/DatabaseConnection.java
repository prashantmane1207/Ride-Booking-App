
package com.ride.util;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class DatabaseConnection {

    private static EntityManagerFactory emf;

    static {
        Map<String, Object> properties = new HashMap<>();

        properties.put(
            "jakarta.persistence.jdbc.url",
            getRequiredEnv("DB_URL")
        );

        properties.put(
            "jakarta.persistence.jdbc.user",
            getRequiredEnv("DB_USER")
        );

        properties.put(
            "jakarta.persistence.jdbc.password",
            getRequiredEnv("DB_PASSWORD")
        );

        emf = Persistence.createEntityManagerFactory(
            "ride", properties
        );

        System.out.println("Database connection initialized.");
    }

    private static String getRequiredEnv(String name) {
        String value = System.getenv(name);

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(
                "Missing environment variable: " + name
            );
        }

        return value;
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }
}
