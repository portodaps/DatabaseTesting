package com.praktikum.database.testing.library.dao;

// Import classes untuk database operations dan model
import com.praktikum.database.testing.library.config.DatabaseConfig;
import com.praktikum.database.testing.library.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) class untuk entity User.
 * Menangani semua operasi CRUD (Create, Read, Update, Delete) untuk tabel users.
 * Menggunakan PreparedStatement untuk mencegah SQL injection.
 */
public class UserDAO {

    /**
     * CREATE - Insert user baru ke database.
     *
     * @param user User object yang akan dibuat (tanpa userId).
     * @return User object yang sudah dibuat (dengan userId & timestamps dari DB).
     * @throws SQLException jika operasi database gagal.
     */
    public User create(User user) throws SQLException {
        String sql =
                "INSERT INTO users (username, email, full_name, phone, role, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?) " +
                        "RETURNING user_id, registration_date, created_at, updated_at";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameter values
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getPhone());

            // Default role jika null
            pstmt.setString(5, user.getRole() != null ? user.getRole() : "member");
            // Default status jika null
            pstmt.setString(6, user.getStatus() != null ? user.getStatus() : "active");

            // Execute dan ambil generated values
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    user.setUserId(rs.getInt("user_id"));
                    user.setRegistrationDate(rs.getTimestamp("registration_date"));
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                    user.setUpdatedAt(rs.getTimestamp("updated_at"));
                }
            }
        }

        return user;
    }

    /**
     * READ - Mencari user berdasarkan ID.
     */
    public Optional<User> findById(Integer userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * READ - Mencari user berdasarkan username.
     */
    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * READ - Mendapatkan semua users dari database (diurutkan berdasarkan user_id).
     */
    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY user_id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }

        return users;
    }

    /**
     * UPDATE - Update data user yang sudah ada.
     *
     * @return true jika ada row yang ter-update, false jika tidak.
     */
    public boolean update(User user) throws SQLException {
        String sql =
                "UPDATE users SET email = ?, full_name = ?, phone = ?, " +
                        "role = ?, status = ?, last_login = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getEmail());
            pstmt.setString(2, user.getFullName());
            pstmt.setString(3, user.getPhone());
            pstmt.setString(4, user.getRole());
            pstmt.setString(5, user.getStatus());
            pstmt.setTimestamp(6, user.getLastLogin());
            pstmt.setInt(7, user.getUserId());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * DELETE - Menghapus user berdasarkan ID.
     *
     * @return true jika delete berhasil, false jika tidak ada row yang terhapus.
     */
    public boolean delete(Integer userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * COUNT - Menghitung total jumlah users.
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    /**
     * UPDATE - Update last_login ke CURRENT_TIMESTAMP untuk user tertentu.
     */
    public boolean updateLastLogin(Integer userId) throws SQLException {
        String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Helper method untuk mapping ResultSet ke User object.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        return User.builder()
                .userId(rs.getInt("user_id"))
                .username(rs.getString("username"))
                .email(rs.getString("email"))
                .fullName(rs.getString("full_name"))
                .phone(rs.getString("phone"))
                .role(rs.getString("role"))
                .status(rs.getString("status"))
                .registrationDate(rs.getTimestamp("registration_date"))
                .lastLogin(rs.getTimestamp("last_login"))
                .createdAt(rs.getTimestamp("created_at"))
                .updatedAt(rs.getTimestamp("updated_at"))
                .build();
    }
}
