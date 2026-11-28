package com.dompetdeadline.model;

import java.util.Objects;

public class Kategori {
    private int id;
    private String nama;
    private JenisTransaksi jenis;

    public Kategori(int id, String nama, JenisTransaksi jenis) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis != null ? jenis : JenisTransaksi.PENGELUARAN;
    }

    public Kategori(String nama, JenisTransaksi jenis) {
        this(0, nama, jenis);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public JenisTransaksi getJenis() {
        return jenis;
    }

    public void setJenis(JenisTransaksi jenis) {
        this.jenis = jenis != null ? jenis : JenisTransaksi.PENGELUARAN;
    }

    @Override
    public String toString() {
        return nama + " (" + jenis.getLabel() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Kategori)) return false;
        Kategori kategori = (Kategori) o;
        return id == kategori.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}