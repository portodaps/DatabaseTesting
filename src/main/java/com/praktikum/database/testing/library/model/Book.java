package com.praktikum.database.testing.library.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Entity class yang merepresentasikan tabel 'books' dalam database.
 * Menyimpan informasi tentang buku yang tersedia di perpustakaan.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    // Primary key dari tabel books
    private Integer bookId;

    // ISBN unik untuk identifikasi buku
    private String isbn;

    // Judul buku
    private String title;

    // Foreign key ke tabel authors
    private Integer authorId;

    // Foreign key ke tabel publishers (nullable)
    private Integer publisherId;

    // Foreign key ke tabel categories (nullable)
    private Integer categoryId;

    // Tahun publikasi buku
    private Integer publicationYear;

    // Jumlah halaman buku
    private Integer pages;

    // Bahasa buku
    private String language;

    // Deskripsi atau sinopsis buku
    private String description;

    // Total jumlah copy buku
    private Integer totalCopies;

    // Jumlah copy yang tersedia untuk dipinjam
    private Integer availableCopies;

    // Harga buku
    private BigDecimal price;

    // Lokasi fisik buku di perpustakaan
    private String location;

    // Status buku: available, unavailable, maintenance
    private String status;

    // Timestamp ketika record dibuat
    private Timestamp createdAt;

    // Timestamp ketika record terakhir diperbarui
    private Timestamp updatedAt;
}
