package com.dompetdeadline.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Transaksi;

public class TransaksiRepository {
    private final DatabaseManager dbManager;

    public TransaksiRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<Transaksi> findAll() throws SQLException {
        String sql = "SELECT tr.id, tr.tanggal, tr.jumlah, tr.kategori_id, tr.tugas_id, tr.catatan, "
                + "k.nama AS nama_kategori, k.jenis AS jenis_kategori, "
                + "tu.judul AS judul_tugas "
                + "FROM transaksi tr "
                + "INNER JOIN kategori k ON k.id = tr.kategori_id "
                + "LEFT JOIN tugas tu ON tu.id = tr.tugas_id "
                + "ORDER BY tr.tanggal DESC, tr.id DESC";
        List<Transaksi> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int rawTugasId = rs.getInt("tugas_id");
                Integer tugasId = rs.wasNull() ? null : rawTugasId;

                Transaksi tr = new Transaksi(
                        rs.getInt("id"),
                        LocalDate.parse(rs.getString("tanggal")),
                        rs.getLong("jumlah"),
                        rs.getInt("kategori_id"),
                        tugasId,
                        rs.getString("catatan")
                );
                tr.setNamaKategori(rs.getString("nama_kategori"));
                tr.setJenisKategori(JenisTransaksi.fromString(rs.getString("jenis_kategori")));
                tr.setJudulTugas(rs.getString("judul_tugas"));
                list.add(tr);
            }
        }
        return list;
    }

    public Transaksi insert(Transaksi transaksi) throws SQLException {
        String sql = "INSERT INTO transaksi (tanggal, jumlah, kategori_id, tugas_id, catatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, transaksi.getTanggal().toString());
            ps.setLong(2, transaksi.getJumlah());
            ps.setInt(3, transaksi.getKategoriId());
            if (transaksi.getTugasId() != null) {
                ps.setInt(4, transaksi.getTugasId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setString(5, transaksi.getCatatan().trim());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    transaksi.setId(keys.getInt(1));
                }
            }
        }
        return transaksi;
    }

    public void update(Transaksi transaksi) throws SQLException {
        String sql = "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, tugas_id = ?, catatan = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transaksi.getTanggal().toString());
            ps.setLong(2, transaksi.getJumlah());
            ps.setInt(3, transaksi.getKategoriId());
            if (transaksi.getTugasId() != null) {
                ps.setInt(4, transaksi.getTugasId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setString(5, transaksi.getCatatan().trim());
            ps.setInt(6, transaksi.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int transaksiId) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transaksiId);
            ps.executeUpdate();
        }
    }
}