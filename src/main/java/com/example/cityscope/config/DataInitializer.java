package com.example.cityscope.config;

import com.example.cityscope.model.*;
import com.example.cityscope.repository.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Fills the database on first start from the course's Towns data files
 * (src/main/resources/data/counties.txt, towns.txt, populations.txt).
 * The files are tab-separated with a header row. Booleans are stored as -1 (true) / 0 (false).
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seed(CountyRepository counties, AppUserRepository users, PasswordEncoder encoder,
                           EntityManager em, TransactionTemplate tx,
                           @Value("${app.admin.password:}") String adminPassword) {
        return args -> {
            if (!users.existsByUsername("cityadmin")) {
                if (adminPassword.isBlank())
                    throw new IllegalStateException("Set APP_ADMIN_PASSWORD in application-secret.properties (see README)");
                users.save(new AppUser("cityadmin", encoder.encode(adminPassword), "ROLE_ADMIN"));
            }

            if (counties.count() > 0) return; // data already imported

            // persist() inserts directly (saveAll would first SELECT every row, because the ids are not generated)
            tx.executeWithoutResult(status -> {
                Map<Integer, County> countyById = new HashMap<>();
                for (String[] r : read("data/counties.txt")) {
                    County c = new County(Integer.parseInt(r[0]), r[1]);
                    countyById.put(c.getId(), c);
                    em.persist(c);
                }

                int townCount = 0;
                for (String[] r : read("data/towns.txt")) {
                    em.persist(new Town(Integer.parseInt(r[0]), r[1], countyById.get(Integer.parseInt(r[2])),
                            isTrue(r[3]), isTrue(r[4])));
                    townCount++;
                }
                em.flush();

                int popCount = 0;
                for (String[] r : read("data/populations.txt")) {
                    em.persist(new Population(Integer.parseInt(r[0]), Integer.parseInt(r[1]),
                            Integer.parseInt(r[2]), Integer.parseInt(r[3])));
                    if (++popCount % 500 == 0) { em.flush(); em.clear(); }
                }

                log.info("Towns database imported: {} counties, {} towns, {} population rows",
                        countyById.size(), townCount, popCount);
            });
        };
    }

    private static boolean isTrue(String v) {
        String s = v.trim();
        return s.equals("-1") || s.equals("1") || s.equalsIgnoreCase("true");
    }

    /** Reads a tab-separated UTF-8 file from the classpath, skipping the header and empty lines. */
    private static List<String[]> read(String path) {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                new ClassPathResource(path).getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = in.readLine()) != null) {
                if (header) { header = false; continue; }
                if (line.isBlank()) continue;
                String[] parts = line.split("\t");
                for (int i = 0; i < parts.length; i++) parts[i] = parts[i].replace("﻿", "").trim();
                rows.add(parts);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
        return rows;
    }
}
