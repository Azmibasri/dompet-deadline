package com.dompetdeadline.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;

public class DompetService {
    private final KategoriRepository kategoriRepo;
    private final TugasRepository tugasRepo;
    private final TransaksiRepository transaksiRepo;

    public DompetService(KategoriRepository kategoriRepo,
                         TugasRepository tugasRepo,
                         TransaksiRepository transaksiRepo) {
        this.kategoriRepo = kategoriRepo;
        this.tugasRepo = tugasRepo;
        this.transaksiRepo = transaksiRepo;
    }

    // --- KATEGORI ---

    public List<Kategori> ambilSemuaKategori() throws SQLException {
        return kategoriRepo.findAll();
    }

    public Kategori tambahKategori(String nama, JenisTransaksi jenis) throws SQLException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama kategori tidak boleh kosong. Masukkan nama kategori, misalnya 'Cetak Laporan'.");
        }
        if (jenis == null) {
            throw new IllegalArgumentException(
                    "Jenis kategori wajib dipilih (Pemasukan atau Pengeluaran).");
        }
        if (kategoriRepo.existsByNamaAndJenis(nama, jenis)) {
            throw new IllegalArgumentException(
                    "Kategori '" + nama.trim() + "' (" + jenis.getLabel() + ") sudah ada. Gunakan nama lain.");
        }
        return kategoriRepo.insert(new Kategori(nama.trim(), jenis));
    }

    // --- TUGAS ---

    public List<Tugas> ambilSemuaTugas() throws SQLException {
        return tugasRepo.findAllWithTotalBiaya();
    }

    public Tugas tambahTugas(Tugas tugas) throws SQLException {
        validasiTugas(tugas);
        return tugasRepo.insert(tugas);
    }

    public void perbaruiTugas(Tugas tugas) throws SQLException {
        if (tugas == null || tugas.getId() <= 0) {
            throw new IllegalArgumentException("Pilih tugas yang ingin diubah terlebih dahulu.");
        }
        validasiTugas(tugas);
        tugasRepo.update(tugas);
    }

    public void ubahStatusSelesai(int tugasId, boolean selesai) throws SQLException {
        if (tugasId <= 0) {
            throw new IllegalArgumentException("Pilih tugas yang valid terlebih dahulu.");
        }
        tugasRepo.updateSelesai(tugasId, selesai);
    }

    public void hapusTugas(int tugasId) throws SQLException {
        if (tugasId <= 0) {
            throw new IllegalArgumentException("Pilih tugas yang ingin dihapus terlebih dahulu.");
        }
        tugasRepo.delete(tugasId);
    }

    public void validasiTugas(Tugas tugas) {
        if (tugas == null) {
            throw new IllegalArgumentException("Data tugas tidak boleh kosong.");
        }
        if (tugas.getJudul() == null || tugas.getJudul().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Judul tugas tidak boleh kosong. Isi dengan nama tugas, misalnya 'Laporan Praktikum PBO'.");
        }
        if (tugas.getMataKuliah() == null || tugas.getMataKuliah().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Mata kuliah tidak boleh kosong. Masukkan nama mata kuliah terkait.");
        }
        if (tugas.getTenggat() == null) {
            throw new IllegalArgumentException(
                    "Tenggat wajib diisi dengan format YYYY-MM-DD HH:mm (contoh: 2026-12-05 23:59).");
        }
        if (tugas.getPrioritas() == null) {
            tugas.setPrioritas(Prioritas.SEDANG);
        }
    }

    // --- TRANSAKSI ---

    public List<Transaksi> ambilSemuaTransaksi() throws SQLException {
        return transaksiRepo.findAll();
    }

    public Transaksi tambahTransaksi(Transaksi transaksi) throws SQLException {
        validasiTransaksi(transaksi);
        return transaksiRepo.insert(transaksi);
    }

    public void perbaruiTransaksi(Transaksi transaksi) throws SQLException {
        if (transaksi == null || transaksi.getId() <= 0) {
            throw new IllegalArgumentException("Pilih transaksi yang ingin diubah terlebih dahulu.");
        }
        validasiTransaksi(transaksi);
        transaksiRepo.update(transaksi);
    }

    public void hapusTransaksi(int transaksiId) throws SQLException {
        if (transaksiId <= 0) {
            throw new IllegalArgumentException("Pilih transaksi yang ingin dihapus terlebih dahulu.");
        }
        transaksiRepo.delete(transaksiId);
    }

    public void validasiTransaksi(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Data transaksi tidak boleh kosong.");
        }
        if (transaksi.getTanggal() == null) {
            throw new IllegalArgumentException(
                    "Tanggal transaksi wajib diisi dengan format YYYY-MM-DD (contoh: 2026-11-29).");
        }
        if (transaksi.getJumlah() <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah uang harus lebih dari 0 rupiah. Masukkan bilangan bulat positif tanpa huruf (contoh: 25000).");
        }
        if (transaksi.getKategoriId() <= 0) {
            throw new IllegalArgumentException(
                    "Kategori wajib dipilih. Pilih kategori yang tersedia atau tambah kategori baru terlebih dahulu.");
        }
    }

    // --- LOGIKA PERHITUNGAN DASHBOARD, GRAFIK, & PENGINGAT ---

    public long hitungTotalPemasukanBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        if (daftarTransaksi == null || bulan == null) {
            return 0L;
        }
        long total = 0L;
        for (Transaksi tr : daftarTransaksi) {
            if (tr.getTanggal() != null
                    && YearMonth.from(tr.getTanggal()).equals(bulan)
                    && tr.getJenisKategori() == JenisTransaksi.PEMASUKAN) {
                total += tr.getJumlah();
            }
        }
        return total;
    }

    public long hitungTotalPengeluaranBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        if (daftarTransaksi == null || bulan == null) {
            return 0L;
        }
        long total = 0L;
        for (Transaksi tr : daftarTransaksi) {
            if (tr.getTanggal() != null
                    && YearMonth.from(tr.getTanggal()).equals(bulan)
                    && tr.getJenisKategori() == JenisTransaksi.PENGELUARAN) {
                total += tr.getJumlah();
            }
        }
        return total;
    }

    public long hitungSisaUangBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        return hitungTotalPemasukanBulan(daftarTransaksi, bulan)
                - hitungTotalPengeluaranBulan(daftarTransaksi, bulan);
    }

    public long hitungTotalBiayaTugasAktif(List<Tugas> daftarTugas) {
        if (daftarTugas == null) {
            return 0L;
        }
        long total = 0L;
        for (Tugas tugas : daftarTugas) {
            if (!tugas.isSelesai()) {
                total += tugas.getTotalBiaya();
            }
        }
        return total;
    }

    public List<Tugas> ambilTigaTenggatTerdekat(List<Tugas> daftarTugas) {
        if (daftarTugas == null) {
            return new ArrayList<>();
        }
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai() && t.getTenggat() != null)
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .limit(3)
                .collect(Collectors.toList());
    }

    public List<Tugas> ambilTugasMendesak24Jam(List<Tugas> daftarTugas, LocalDateTime sekarang) {
        if (daftarTugas == null || sekarang == null) {
            return new ArrayList<>();
        }
        LocalDateTime batas24Jam = sekarang.plusHours(24);
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai() && t.getTenggat() != null)
                .filter(t -> !t.getTenggat().isBefore(sekarang) && !t.getTenggat().isAfter(batas24Jam))
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .collect(Collectors.toList());
    }

    public Map<String, Long> hitungPengeluaranPerKategori(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        Map<String, Long> sementara = new HashMap<>();
        if (daftarTransaksi == null || bulan == null) {
            return sementara;
        }
        for (Transaksi tr : daftarTransaksi) {
            if (tr.getTanggal() != null
                    && YearMonth.from(tr.getTanggal()).equals(bulan)
                    && tr.getJenisKategori() == JenisTransaksi.PENGELUARAN) {
                String namaKat = tr.getNamaKategori() != null ? tr.getNamaKategori() : "Lainnya";
                sementara.merge(namaKat, tr.getJumlah(), Long::sum);
            }
        }
        return sementara.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}