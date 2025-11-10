package com.db.bsuir.service;

import com.db.bsuir.model.dto.ColumnDefinition;
import com.db.bsuir.model.dto.SavedQuery;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.stream.Collectors;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DatabaseManager {
    private final HikariDataSource dataSource;
    private static final String SCHEMA_NAME = "military_schema";

    @Autowired
    public DatabaseManager(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    private void validateIdentifier(String identifier) {
        if (!identifier.matches("^[a-zA-Z_][a-zA-Z0-9_]*$")) {
            throw new IllegalArgumentException("Invalid identifier: " + identifier);
        }
    }

    public void createTable(String tableName, List<ColumnDefinition> columns) throws SQLException {
        validateIdentifier(tableName);

        // Проверяем существование схемы и создаем если нужно
        ensureSchemaExists();

        StringBuilder sql = new StringBuilder("CREATE TABLE ")
                .append(SCHEMA_NAME).append(".").append(tableName)
                .append(" (");

        for (int i = 0; i < columns.size(); i++) {
            ColumnDefinition col = columns.get(i);
            validateIdentifier(col.getName());
            sql.append(col.getName()).append(" ").append(col.getType());
            if (!col.isNullable()) {
                sql.append(" NOT NULL");
            }
            if (i < columns.size() - 1) {
                sql.append(", ");
            }
        }
        sql.append(")");

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql.toString());
        }
    }

    private void ensureSchemaExists() throws SQLException {
        String checkSchemaSql = "SELECT schema_name FROM information_schema.schemata WHERE schema_name = '" + SCHEMA_NAME + "'";
        String createSchemaSql = "CREATE SCHEMA " + SCHEMA_NAME;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkSchemaSql)) {

            if (!rs.next()) {
                // Схема не существует, создаем ее
                stmt.execute(createSchemaSql);
            }
        }
    }

    public void dropTable(String tableName) throws SQLException {
        validateIdentifier(tableName);
        String sql = "DROP TABLE " + SCHEMA_NAME + "." + tableName;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public List<Map<String, Object>> executeQuery(String query) throws SQLException {
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(metaData.getColumnName(i), rs.getObject(i));
                }
                result.add(row);
            }
        }
        return result;
    }

    public void saveQuery(String name, String query) throws SQLException {
        String sql = "INSERT INTO saved_queries (name, query) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, query);
            stmt.executeUpdate();
        }
    }

    public List<SavedQuery> getSavedQueries() throws SQLException {
        List<SavedQuery> queries = new ArrayList<>();
        String sql = "SELECT id, name, query, created_at FROM saved_queries";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                SavedQuery sq = new SavedQuery();
                sq.setId(rs.getInt("id"));
                sq.setName(rs.getString("name"));
                sq.setQuery(rs.getString("query"));
                sq.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                queries.add(sq);
            }
        }
        return queries;
    }

    public List<Map<String, Object>> getTableRows(String tableName) throws SQLException {
        validateIdentifier(tableName);
        List<Map<String, Object>> rows = new ArrayList<>();
        String sql = "SELECT * FROM " + SCHEMA_NAME + "." + tableName;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(metaData.getColumnName(i), rs.getObject(i));
                }
                rows.add(row);
            }
        }
        return rows;
    }

    public void deleteRow(String tableName, Integer id) throws SQLException {
        validateIdentifier(tableName);
        String sql = String.format("DELETE FROM military_schema.%s WHERE id = ?", tableName);

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, id);
            stmt.executeUpdate();
        }
    }

    public void backupDatabase() throws SQLException, IOException {
        List<String> tableNames = getAllTableNames();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             PrintWriter writer = new PrintWriter(new FileWriter("backup.sql"))) {

            writer.println("SET search_path TO military_schema;");

            for (String tableName : tableNames) {
                // Backup table structure
                String createTableSQL = getCreateTableSQL(tableName);
                writer.println(createTableSQL);

                // Backup table data
                String selectSQL = "SELECT * FROM military_schema." + tableName;
                try (ResultSet rs = stmt.executeQuery(selectSQL)) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    while (rs.next()) {
                        StringBuilder insertSQL = new StringBuilder("INSERT INTO military_schema.")
                                .append(tableName)
                                .append(" (");
                        StringBuilder valuesSQL = new StringBuilder("VALUES (");

                        for (int i = 1; i <= columnCount; i++) {
                            insertSQL.append(metaData.getColumnName(i));
                            valuesSQL.append("'").append(rs.getObject(i)).append("'");
                            if (i < columnCount) {
                                insertSQL.append(", ");
                                valuesSQL.append(", ");
                            }
                        }

                        insertSQL.append(") ").append(valuesSQL).append(");");
                        writer.println(insertSQL.toString());
                    }
                }
            }
        }
    }

    public List<String> getAllTableNames() throws SQLException {
        List<String> tableNames = new ArrayList<>();
        try (Connection conn = getConnection();
             ResultSet rs = conn.getMetaData().getTables(null, "military_schema" , "%", new String[]{"TABLE"})) {

            while (rs.next()) {
                tableNames.add(rs.getString("TABLE_NAME"));
            }
        }
        return tableNames;
    }

    private String getCreateTableSQL(String tableName) throws SQLException {
        StringBuilder sql = new StringBuilder("CREATE TABLE military_schema.")
                .append(tableName)
                .append(" (");

        try (Connection conn = getConnection();
             ResultSet rs = conn.getMetaData().getColumns(null, "military_schema", tableName, "%")) {

            while (rs.next()) {
                String columnName = rs.getString("COLUMN_NAME");
                String columnType = rs.getString("TYPE_NAME");
                int nullable = rs.getInt("NULLABLE");

                sql.append(columnName).append(" ").append(columnType);
                if (nullable == DatabaseMetaData.columnNoNulls) {
                    sql.append(" NOT NULL");
                }
                sql.append(", ");
            }

            sql.setLength(sql.length() - 2);
            sql.append(");");
        }

        return sql.toString();
    }

    public Path exportQueryToExcel(String query, String fileName) throws SQLException, IOException {
        List<Map<String, Object>> result = executeQuery(query);
        Path filePath = Paths.get(fileName);

        try (Workbook workbook = new XSSFWorkbook();
             OutputStream out = Files.newOutputStream(filePath)) {

            Sheet sheet = workbook.createSheet("QueryResult");

            // Create header
            if (!result.isEmpty()) {
                Row headerRow = sheet.createRow(0);
                int cellIndex = 0;
                for (String columnName : result.get(0).keySet()) {
                    headerRow.createCell(cellIndex++).setCellValue(columnName);
                }
            }

            // Create data rows
            int rowIndex = 1;
            for (Map<String, Object> row : result) {
                Row dataRow = sheet.createRow(rowIndex++);
                int cellIndex = 0;
                for (Object value : row.values()) {
                    Cell cell = dataRow.createCell(cellIndex++);
                    if (value != null) {
                        if (value instanceof Number) {
                            cell.setCellValue(((Number) value).doubleValue());
                        } else {
                            cell.setCellValue(value.toString());
                        }
                    }
                }
            }

            // Auto-size columns
            for (int i = 0; i < result.get(0).size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
        }

        return filePath;
    }

    public void insertRow(String tableName, Map<String, Object> rowData) throws SQLException {
        validateIdentifier(tableName);
        rowData.keySet().forEach(this::validateIdentifier);

        String columns = String.join(", ", rowData.keySet());
        String placeholders = rowData.keySet().stream()
                .map(k -> "?")
                .collect(Collectors.joining(", "));

        String sql = String.format("INSERT INTO military_schema.%s (%s) VALUES (%s)",
                tableName, columns, placeholders);

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            int index = 1;
            for (Map.Entry<String, Object> entry : rowData.entrySet()) {
                if (entry.getKey().equals("auditdate") && entry.getValue() instanceof String) {
                    // Convert String to java.sql.Date or java.sql.Timestamp
                    String dateStr = (String) entry.getValue();
                    try {
                        java.util.Date parsedDate = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
                        stmt.setDate(index++, new Date(parsedDate.getTime()));
                    } catch (ParseException e) {
                        throw new SQLException("Invalid date format for auditdate", e);
                    }
                } else {
                    stmt.setObject(index++, entry.getValue());
                }
            }
            stmt.executeUpdate();
        }
    }

    public void updateRow(String tableName, Integer id, Map<String, Object> rowData) throws SQLException {
        validateIdentifier(tableName);
        rowData.keySet().forEach(this::validateIdentifier);

        // Удаляем id из данных обновления, если он там есть
        rowData.remove("id");
        rowData.remove("ID");
        rowData.remove("Id");

        String setClause = rowData.keySet().stream()
                .map(column -> column + " = ?")
                .collect(Collectors.joining(", "));

        String sql = String.format("UPDATE military_schema.%s SET %s WHERE id = ?",
                tableName, setClause);

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int index = 1;
            for (Map.Entry<String, Object> entry : rowData.entrySet()) {
                Object value = entry.getValue();

                // Обработка специальных типов данных
                if (value instanceof String) {
                    String strValue = (String) value;
                    if (entry.getKey().toLowerCase().contains("date")) {
                        try {
                            java.util.Date parsedDate = new SimpleDateFormat("yyyy-MM-dd").parse(strValue);
                            stmt.setDate(index++, new Date(parsedDate.getTime()));
                        } catch (ParseException e) {
                            stmt.setString(index++, strValue); // Если не удалось распарсить, сохраняем как строку
                        }
                    } else {
                        stmt.setString(index++, strValue);
                    }
                } else if (value instanceof Integer) {
                    stmt.setInt(index++, (Integer) value);
                } else if (value instanceof Boolean) {
                    stmt.setBoolean(index++, (Boolean) value);
                } else {
                    stmt.setObject(index++, value);
                }
            }
            stmt.setInt(index, id);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Не найдена строка с id = " + id);
            }
        }
    }
}