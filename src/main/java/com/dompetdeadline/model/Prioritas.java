package com.dompetdeadline.model;

public enum Prioritas {
    TINGGI("Tinggi"),
    SEDANG("Sedang"),
    RENDAH("Rendah");

    private final String label;

    Prioritas(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Prioritas fromString(String value) {
        if (value == null) {
            return SEDANG;
        }
        for (Prioritas prioritas : values()) {
            if (prioritas.name().equalsIgnoreCase(value.trim())
                    || prioritas.label.equalsIgnoreCase(value.trim())) {
                return prioritas;
            }
        }
        return SEDANG;
    }

    @Override
    public String toString() {
        return label;
    }
}