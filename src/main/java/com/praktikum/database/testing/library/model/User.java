package com.praktikum.database.testing.library.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

/**
 * Entity class yang merepresentasikan tabel 'users' dalam database.
 * Menggunakan Lombok annotations untuk mengurangi boilerplate code.
 */
@Data                   // Generate getter, setter, toString, equals, hashCode
@Builder                // Builder pattern untuk pembuatan object fleksibel
@NoArgsConstructor      // Constructor tanpa parameter
@AllArgsConstructor     // Constructor dengan semua parameter
public class User {

    // Primary key dari tabel users
    private Integer userId;

    // Username unik untuk login
    private String username;

    // Email unik
    private String email;

    // Nama lengkap user
    private String fullName;

    // Nomor telepon (opsional)
    private String phone;

    // Role user: member, librarian, admin
    private String role;

    // Status akun: active, inactive, suspended
    private String status;

    // Tanggal pendaftaran user (generated oleh DB)
    private Timestamp registrationDate;

    // Login terakhir (opsional)
    private Timestamp lastLogin;

    // Record creation timestamp (auto-generated)
    private Timestamp createdAt;

    // Record update timestamp (auto-generated via trigger)
    private Timestamp updatedAt;
}
