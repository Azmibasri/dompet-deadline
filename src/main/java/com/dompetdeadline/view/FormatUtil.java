package com.dompetdeadline.view;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class FormatUtil {
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter DATETIME_DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID_LOCALE);
    private static final DateTimeFormatter DATETIME_INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter MONTH_DISPLAY = DateTimeFormatter.ofPattern("MMMM yyyy", ID_LOCALE);

    private FormatUtil() {
    }

    public static String formatRupiah(long nominal) {
        NumberFormat nf = NumberFormat.getIntegerInstance(ID_LOCALE);
        if (nominal < 0) {
            return "-Rp " + nf.format(Math.abs(nominal));
        }
        return "Rp " + nf.format(nominal);
    }

    public static String formatRupiahRingkas(long nominal) {
        long abs = Math.abs(nominal);
        String prefix = nominal < 0 ? "-Rp " : "Rp ";
        if (abs >= 1_000_000_000L) {
            return prefix + String.format(ID_LOCALE, "%.1fM", abs / 1_000_000_000.0);
        }
        if (abs >= 1_000_000L) {
            return prefix + String.format(ID_LOCALE, "%.1fjt", abs / 1_000_000.0);
        }
        if (abs >= 1_000L) {
            return prefix + String.format(ID_LOCALE, "%.0frb", abs / 1_000.0);
        }
        return prefix + abs;
    }

    public static String formatTanggal(LocalDate tanggal) {
        return tanggal != null ? tanggal.format(DATE_DISPLAY) : "-";
    }

    public static String formatTenggat(LocalDateTime tenggat) {
        return tenggat != null ? tenggat.format(DATETIME_DISPLAY) : "-";
    }

    public static String formatTenggatInput(LocalDateTime tenggat) {
        return tenggat != null ? tenggat.format(DATETIME_INPUT) : "";
    }

    public static String formatBulan(YearMonth bulan) {
        return bulan != null ? bulan.format(MONTH_DISPLAY) : "-";
    }

    public static long parseRupiah(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Jumlah uang tidak boleh kosong. Masukkan angka bulat positif (contoh: 25000).");
        }
        String bersih = teks.trim().replace(".", "").replace(",", "").replace(" ", "");
        try {
            long nilai = Long.parseLong(bersih);
            if (nilai <= 0) {
                throw new IllegalArgumentException(
                        "Jumlah uang harus lebih dari 0 rupiah. Masukkan bilangan bulat positif (contoh: 25000).");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Format jumlah uang tidak valid. Masukkan angka bulat saja tanpa huruf atau simbol (contoh: 25000).");
        }
    }

    public static LocalDate parseTanggal(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Tanggal tidak boleh kosong. Gunakan format YYYY-MM-DD (contoh: 2026-11-29).");
        }
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Format tanggal salah. Gunakan format YYYY-MM-DD (contoh: 2026-11-29).");
        }
    }

    public static LocalDateTime parseTenggat(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Tenggat tidak boleh kosong. Gunakan format YYYY-MM-DD HH:mm (contoh: 2026-12-05 23:59).");
        }
        try {
            return LocalDateTime.parse(teks.trim(), DATETIME_INPUT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Format tenggat salah. Gunakan format YYYY-MM-DD HH:mm (contoh: 2026-12-05 23:59).");
        }
    }
}