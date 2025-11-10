package com.db.bsuir.controller;

import com.db.bsuir.model.dto.*;
import com.db.bsuir.service.DatabaseManager;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class DatabaseController {
    private final DatabaseManager databaseManager;


    private boolean hasAdminRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println(authentication.getAuthorities());
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));
    }

    private void checkAdminAccess() {
        if (!hasAdminRole()) {
            throw new AccessDeniedException("Доступ запрещен. Требуется роль ADMIN");
        }
    }


    @Autowired
    public DatabaseController(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @PostMapping("/tables")
    public ResponseEntity<?> createTable(@RequestBody CreateTableRequest request) {
        try {
            databaseManager.createTable(request.getTableName(), request.getColumns());
            return ResponseEntity.ok().build();
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @DeleteMapping("/tables/{tableName}")
    public ResponseEntity<?> dropTable(@PathVariable String tableName) {
        try {
            databaseManager.dropTable(tableName);
            return ResponseEntity.ok().build();
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/queries/execute")
    public ResponseEntity<?> executeQuery(@RequestBody Map<String, String> request) {
        try {
            List<Map<String, Object>> result = databaseManager.executeQuery(request.get("query"));
            return ResponseEntity.ok(result);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/queries")
    public ResponseEntity<?> saveQuery(@RequestBody SaveQueryRequest request) {
        try {
            databaseManager.saveQuery(request.getName(), request.getQuery());
            return ResponseEntity.ok().build();
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @GetMapping("/queries")
    public ResponseEntity<?> getSavedQueries() {
        try {
            List<SavedQuery> queries = databaseManager.getSavedQueries();
            return ResponseEntity.ok(queries);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @GetMapping("/tables/{tableName}/rows")
    public ResponseEntity<?> getTableRows(@PathVariable String tableName) {
        try {
            if (("conscript".equals(tableName)) && !hasAdminRole()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Доступ запрещен. Только администраторы могут удалять из таблицы " + tableName);
            }
            List<Map<String, Object>> rows = databaseManager.getTableRows(tableName);
            return ResponseEntity.ok(rows);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @DeleteMapping("/tables/{tableName}/rows/{id}")
    public ResponseEntity<?> deleteRow(
            @PathVariable String tableName,
            @PathVariable Integer id) {
        try {
            if (("conscript".equals(tableName)) && !hasAdminRole()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Доступ запрещен. Только администраторы могут удалять из таблицы " + tableName);
            }
            databaseManager.deleteRow(tableName, id);
            return ResponseEntity.ok().build();
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/backup")
    public ResponseEntity<?> backupDatabase() {
        try {
            databaseManager.backupDatabase();
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/export")
    public ResponseEntity<Resource> exportQueryToExcel(@RequestBody Map<String, String> request) {
        try {
            String query = request.get("query");
            String fileName = request.getOrDefault("fileName", "export.xlsx");

            Path filePath = databaseManager.exportQueryToExcel(query, fileName);

            Resource resource = new InputStreamResource(Files.newInputStream(filePath));

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(Files.size(filePath))
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ByteArrayResource(("Error: " + e.getMessage()).getBytes()));
        }
    }

    @PostMapping("/tables/{tableName}/rows")
    public ResponseEntity<?> insertRow(
            @PathVariable String tableName,
            @RequestBody Map<String, Object> rowData) {
        try {
            databaseManager.insertRow(tableName, rowData);
            return ResponseEntity.ok().build();
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PatchMapping("/tables/{tableName}/rows/{id}")
    public ResponseEntity<?> updateRow(
            @PathVariable String tableName,
            @PathVariable Integer id,
            @RequestBody Map<String, Object> rowData) {
        try {
            databaseManager.updateRow(tableName, id, rowData);
            return ResponseEntity.ok().build();
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @GetMapping("/get/tables")
    public ResponseEntity<?> getAllTableNames() {
        try {
            List<String> tableNames = databaseManager.getAllTableNames();
            return ResponseEntity.ok(tableNames);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }
}