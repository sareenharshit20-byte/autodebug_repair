package com.autodebug.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO demonstrating {@link PreparedStatement}, {@link ResultSet}, and parameterized queries
 * for the {@code projects} table across both MySQL and H2.
 */
public class ProjectDAO {

    public record ProjectRecord(String id, String name, String rootPath, Instant createdAt) {}

    private final DatabaseManager dbManager;

    public ProjectDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public ProjectDAO() {
        this(DatabaseManager.getInstance());
    }

    public void save(ProjectRecord record) throws SQLException {
        try (Connection conn = dbManager.getConnection()) {
            saveInTransaction(conn, record);
        }
    }

    public void saveInTransaction(Connection conn, ProjectRecord record) throws SQLException {
        String checkSql = "SELECT id FROM projects WHERE id = ?";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setString(1, record.id());
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    String updateSql = "UPDATE projects SET name = ?, root_path = ?, created_at = ? WHERE id = ?";
                    try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                        updatePs.setString(1, record.name());
                        updatePs.setString(2, record.rootPath());
                        updatePs.setTimestamp(3, Timestamp.from(record.createdAt()));
                        updatePs.setString(4, record.id());
                        updatePs.executeUpdate();
                    }
                } else {
                    String insertSql = "INSERT INTO projects (id, name, root_path, created_at) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                        insertPs.setString(1, record.id());
                        insertPs.setString(2, record.name());
                        insertPs.setString(3, record.rootPath());
                        insertPs.setTimestamp(4, Timestamp.from(record.createdAt()));
                        insertPs.executeUpdate();
                    }
                }
            }
        }
    }

    public Optional<ProjectRecord> findById(String id) throws SQLException {
        String sql = "SELECT id, name, root_path, created_at FROM projects WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<ProjectRecord> findAll() throws SQLException {
        List<ProjectRecord> list = new ArrayList<>();
        String sql = "SELECT id, name, root_path, created_at FROM projects ORDER BY created_at DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean delete(String id) throws SQLException {
        String sql = "DELETE FROM projects WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private ProjectRecord mapRow(ResultSet rs) throws SQLException {
        return new ProjectRecord(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("root_path"),
                rs.getTimestamp("created_at").toInstant()
        );
    }
}
