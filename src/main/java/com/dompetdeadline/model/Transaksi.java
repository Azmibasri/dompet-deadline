package com.dompetdeadline.model;

import java.time.LocalDate;

public class Transaksi {
    private int id;
    private LocalDate tanggal;
    private long jumlah;
    private int kategoriId;
    private Integer tugasId;
    private String catatan;

    // Atribut bantu hasil JOIN untuk tampilan tabel dan ekspor CSV
    private String namaKategori;
    private JenisTransaksi jenisKategori;
    private String judulTugas;

    public Transaksi(int id, LocalDate tanggal, long jumlah, int kategoriId,
                     Integer tugasId, String catatan) {
        this.id = id;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.kategoriId = kategoriId;
        this.tugasId = tugasId;
        this.catatan = catatan != null ? catatan : "";
    }

    public Transaksi(LocalDate tanggal, long jumlah, int kategoriId,
                     Integer tugasId, String catatan) {
        this(0, tanggal, jumlah, kategoriId, tugasId, catatan);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public long getJumlah() {
        return jumlah;
    }

    public void setJumlah(long jumlah) {
        this.jumlah = jumlah;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }

    public Integer getTugasId() {
        return tugasId;
    }

    public void setTugasId(Integer tugasId) {
        this.tugasId = tugasId;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan != null ? catatan : "";
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public JenisTransaksi getJenisKategori() {
        return jenisKategori;
    }

    public void setJenisKategori(JenisTransaksi jenisKategori) {
        this.jenisKategori = jenisKategori;
    }

    public String getJudulTugas() {
        return judulTugas;
    }

    public void setJudulTugas(String judulTugas) {
        this.judulTugas = judulTugas;
    }
}