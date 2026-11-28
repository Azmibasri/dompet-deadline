package com.dompetdeadline.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Tugas {
    private int id;
    private String judul;
    private String mataKuliah;
    private LocalDateTime tenggat;
    private Prioritas prioritas;
    private boolean selesai;
    private long totalBiaya;

    public Tugas(int id, String judul, String mataKuliah, LocalDateTime tenggat,
                 Prioritas prioritas, boolean selesai) {
        this.id = id;
        this.judul = judul;
        this.mataKuliah = mataKuliah;
        this.tenggat = tenggat;
        this.prioritas = prioritas != null ? prioritas : Prioritas.SEDANG;
        this.selesai = selesai;
        this.totalBiaya = 0L;
    }

    public Tugas(String judul, String mataKuliah, LocalDateTime tenggat, Prioritas prioritas) {
        this(0, judul, mataKuliah, tenggat, prioritas, false);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getMataKuliah() {
        return mataKuliah;
    }

    public void setMataKuliah(String mataKuliah) {
        this.mataKuliah = mataKuliah;
    }

    public LocalDateTime getTenggat() {
        return tenggat;
    }

    public void setTenggat(LocalDateTime tenggat) {
        this.tenggat = tenggat;
    }

    public Prioritas getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(Prioritas prioritas) {
        this.prioritas = prioritas != null ? prioritas : Prioritas.SEDANG;
    }

    public boolean isSelesai() {
        return selesai;
    }

    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }

    public long getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(long totalBiaya) {
        this.totalBiaya = Math.max(0L, totalBiaya);
    }

    @Override
    public String toString() {
        if (mataKuliah == null || mataKuliah.isBlank()) {
            return judul;
        }
        return judul + " - " + mataKuliah;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tugas)) return false;
        Tugas tugas = (Tugas) o;
        return id == tugas.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}