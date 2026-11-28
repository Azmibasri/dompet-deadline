package com.dompetdeadline.service;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DompetServiceTest {

    private DompetService service;

    @BeforeEach
    void setUp() {
        service = new DompetService(null, null, null);
    }

    @Test
    void hitungSisaUangBulanHanyaMenghitungBulanTerpilih() {
        Transaksi masukNov = buatTransaksi(LocalDate.of(2026, 11, 1), 1500000L, "Uang Saku", JenisTransaksi.PEMASUKAN);
        Transaksi keluarNov1 = buatTransaksi(LocalDate.of(2026, 11, 5), 350000L, "Makan", JenisTransaksi.PENGELUARAN);
        Transaksi keluarNov2 = buatTransaksi(LocalDate.of(2026, 11, 10), 150000L, "Cetak", JenisTransaksi.PENGELUARAN);
        Transaksi keluarOkt = buatTransaksi(LocalDate.of(2026, 10, 28), 500000L, "Makan", JenisTransaksi.PENGELUARAN);

        long sisa = service.hitungSisaUangBulan(
                Arrays.asList(masukNov, keluarNov1, keluarNov2, keluarOkt),
                YearMonth.of(2026, 11)
        );

        assertEquals(1000000L, sisa);
    }

    @Test
    void ambilTugasMendesak24JamHanyaMengambilTugasAktifDalamRentang() {
        LocalDateTime sekarang = LocalDateTime.of(2026, 11, 29, 10, 0);

        Tugas mendesak1 = new Tugas(1, "Laporan PBO", "PBO", sekarang.plusHours(5), Prioritas.TINGGI, false);
        Tugas mendesak2 = new Tugas(2, "Slide Presentasi", "RPL", sekarang.plusHours(24), Prioritas.SEDANG, false);
        Tugas sudahSelesai = new Tugas(3, "Quiz Selesai", "PBO", sekarang.plusHours(2), Prioritas.TINGGI, true);
        Tugas masihLama = new Tugas(4, "Proyek Akhir", "Basis Data", sekarang.plusHours(48), Prioritas.RENDAH, false);
        Tugas sudahLewat = new Tugas(5, "Tugas Telat", "OS", sekarang.minusHours(1), Prioritas.TINGGI, false);

        List<Tugas> hasil = service.ambilTugasMendesak24Jam(
                Arrays.asList(mendesak2, sudahSelesai, masihLama, sudahLewat, mendesak1),
                sekarang
        );

        assertEquals(2, hasil.size());
        assertEquals("Laporan PBO", hasil.get(0).getJudul());
        assertEquals("Slide Presentasi", hasil.get(1).getJudul());
    }

    @Test
    void ambilTigaTenggatTerdekatDanHitungTotalBiayaTugasAktif() {
        LocalDateTime dasar = LocalDateTime.of(2026, 12, 1, 12, 0);

        Tugas t1 = new Tugas(1, "Tugas A", "MK1", dasar.plusDays(3), Prioritas.SEDANG, false);
        t1.setTotalBiaya(20000L);
        Tugas t2 = new Tugas(2, "Tugas B", "MK2", dasar.plusDays(1), Prioritas.TINGGI, false);
        t2.setTotalBiaya(35000L);
        Tugas t3 = new Tugas(3, "Tugas C", "MK3", dasar.plusDays(2), Prioritas.RENDAH, false);
        t3.setTotalBiaya(15000L);
        Tugas t4 = new Tugas(4, "Tugas D", "MK4", dasar.plusDays(5), Prioritas.RENDAH, false);
        t4.setTotalBiaya(10000L);
        Tugas tSelesai = new Tugas(5, "Tugas Selesai", "MK5", dasar.plusHours(2), Prioritas.TINGGI, true);
        tSelesai.setTotalBiaya(90000L);

        List<Tugas> semua = Arrays.asList(t1, t2, t3, t4, tSelesai);
        List<Tugas> top3 = service.ambilTigaTenggatTerdekat(semua);
        long totalBiayaAktif = service.hitungTotalBiayaTugasAktif(semua);

        assertEquals(3, top3.size());
        assertEquals("Tugas B", top3.get(0).getJudul());
        assertEquals("Tugas C", top3.get(1).getJudul());
        assertEquals("Tugas A", top3.get(2).getJudul());
        assertEquals(80000L, totalBiayaAktif);
    }

    @Test
    void hitungPengeluaranPerKategoriMengelompokkanDanMengurutkanTertinggi() {
        Transaksi t1 = buatTransaksi(LocalDate.of(2026, 11, 2), 20000L, "Cetak", JenisTransaksi.PENGELUARAN);
        Transaksi t2 = buatTransaksi(LocalDate.of(2026, 11, 3), 30000L, "Cetak", JenisTransaksi.PENGELUARAN);
        Transaksi t3 = buatTransaksi(LocalDate.of(2026, 11, 4), 120000L, "Makan", JenisTransaksi.PENGELUARAN);
        Transaksi t4 = buatTransaksi(LocalDate.of(2026, 11, 5), 500000L, "Uang Saku", JenisTransaksi.PEMASUKAN);

        Map<String, Long> hasil = service.hitungPengeluaranPerKategori(
                Arrays.asList(t1, t2, t3, t4),
                YearMonth.of(2026, 11)
        );

        assertEquals(2, hasil.size());
        assertEquals(120000L, hasil.get("Makan"));
        assertEquals(50000L, hasil.get("Cetak"));
        assertEquals("Makan", hasil.keySet().iterator().next());
    }

    @Test
    void validasiTransaksiMenolakJumlahNolAtauNegatif() {
        Transaksi tidakValid = new Transaksi(LocalDate.of(2026, 11, 29), 0L, 1, null, "Test");
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.validasiTransaksi(tidakValid)
        );
        assertTrue(ex.getMessage().contains("lebih dari 0"));
    }

    private Transaksi buatTransaksi(LocalDate tanggal, long jumlah, String kategori, JenisTransaksi jenis) {
        Transaksi tr = new Transaksi(tanggal, jumlah, 1, null, "");
        tr.setNamaKategori(kategori);
        tr.setJenisKategori(jenis);
        return tr;
    }
}