package com.dompetdeadline.model;

public enum JenisTransaksi {
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran");

    private final String label;

    JenisTransaksi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static JenisTransaksi fromString(String value) {
        if (value == null) {
            return PENGELUARAN;
        }
        for (JenisTransaksi jenis : values()) {
            if (jenis.name().equalsIgnoreCase(value.trim())
                    || jenis.label.equalsIgnoreCase(value.trim())) {
                return jenis;
            }
        }
        return PENGELUARAN;
    }

    @Override
    public String toString() {
        return label;
    }
}