package com.dompetdeadline.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private final String jdbcUrl;

    public DatabaseManager() {
        Path appDir = Paths.get(System.getProperty("user.home"), ".dompet-deadline");
        try {
            Files.createDirectories(appDir);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membuat folder penyimpanan database di: " + appDir, e);
        }
        Path dbFile = appDir.resolve("dompet_deadline.db");
        this.jdbcUrl = "jdbc:sqlite:" + dbFile.toAbsolutePath();
    }

    public DatabaseManager(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public void initializeDatabase() throws SQLException {
        String sqlKategori = "CREATE TABLE IF NOT EXISTS kategori ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nama TEXT NOT NULL, "
                + "jenis TEXT NOT NULL, "
                + "UNIQUE(nama, jenis)"
                + ");";

        String sqlTugas = "CREATE TABLE IF NOT EXISTS tugas ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "judul TEXT NOT NULL, "
                + "mata_kuliah TEXT NOT NULL, "
                + "tenggat TEXT NOT NULL, "
                + "prioritas TEXT NOT NULL, "
                + "selesai INTEGER NOT NULL DEFAULT 0"
                + ");";

        String sqlTransaksi = "CREATE TABLE IF NOT EXISTS transaksi ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tanggal TEXT NOT NULL, "
                + "jumlah INTEGER NOT NULL, "
                + "kategori_id INTEGER NOT NULL, "
                + "tugas_id INTEGER, "
                + "catatan TEXT, "
                + "FOREIGN KEY (kategori_id) REFERENCES kategori(id) ON DELETE RESTRICT, "
                + "FOREIGN KEY (tugas_id) REFERENCES tugas(id) ON DELETE SET NULL"
                + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlKategori);
            stmt.execute(sqlTugas);
            stmt.execute(sqlTransaksi);
            seedDefaultKategoriIfEmpty(conn);
        }
    }

    private void seedDefaultKategoriIfEmpty(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM kategori";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String[][] defaults = {
                {"Uang Saku", "PEMASUKAN"},
                {"Beasiswa", "PEMASUKAN"},
                {"Freelance", "PEMASUKAN"},
                {"Makan & Minum", "PENGELUARAN"},
                {"Cetak & Fotokopi", "PENGELUARAN"},
                {"Alat Tulis & Bahan", "PENGELUARAN"},
                {"Transportasi", "PENGELUARAN"},
                {"Internet & Kuota", "PENGELUARAN"}
        };

        String insertSql = "INSERT OR IGNORE INTO kategori (nama, jenis) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            for (String[] item : defaults) {
                ps.setString(1, item[0]);
                ps.setString(2, item[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}