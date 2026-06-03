package com.pao.proiect.fooddelivery.audit;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class AuditService {
    private static AuditService instance;
    private static final String FILE_NAME = "audit.csv";
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AuditService() {
    }

    public static synchronized AuditService getInstance() {
        if (instance == null) {
            instance = new AuditService();
        }
        return instance;
    }

    public synchronized void log(String action) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            writer.println(action + "," + LocalDateTime.now().format(formatter));
        } catch (IOException e) {
            System.out.println("Eroare audit: " + e.getMessage());
        }
    }
}
