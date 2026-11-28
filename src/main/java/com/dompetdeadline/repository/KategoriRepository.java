package com.dompetdeadline.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Kategori;

public class KategoriRepository {
    private final DatabaseManager dbManager;

    public KategoriRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<Kategori> findAll() throws SQLException {
        String sql = "SELECT id, nama, jenis FROM kategori ORDER BY jenis ASC, nama ASC";
        List<Kategori> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Kategori> findByJenis(JenisTransaksi jenis) throws SQLException {
        String sql = "SELECT id, nama, jenis FROM kategori WHERE jenis = ? ORDER BY nama ASC";
        List<Kategori> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, jenis.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean existsByNamaAndJenis(String nama, JenisTransaksi jenis) throws SQLException {
        String sql = "SELECT 1 FROM kategori WHERE LOWER(nama) = LOWER(?) AND jenis = ? LIMIT 1";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama.trim());
            ps.setString(2, jenis.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Kategori insert(Kategori kategori) throws SQLException {
        String sql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kategori.getNama().trim());
            ps.setString(2, kategori.getJenis().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    kategori.setId(keys.getInt(1));
                }
            }
        }
        return kategori;
    }

    private Kategori mapRow(ResultSet rs) throws SQLException {
        return new Kategori(
                rs.getInt("id"),
                rs.getString("nama"),
                JenisTransaksi.fromString(rs.getString("jenis"))
        );
    }
}