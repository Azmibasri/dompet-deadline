package com.dompetdeadline.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.dompetdeadline.model.Transaksi;

public class CsvExportService {

    public void eksporTransaksi(List<Transaksi> daftarTransaksi, Path targetFile) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
            writer.write("tanggal,kategori,jenis,jumlah,tugas_terkait,catatan");
            writer.newLine();

            if (daftarTransaksi == null) {
                return;
            }
            for (Transaksi tr : daftarTransaksi) {
                String tanggal = tr.getTanggal() != null ? tr.getTanggal().toString() : "";
                String kategori = tr.getNamaKategori() != null ? tr.getNamaKategori() : "";
                String jenis = tr.getJenisKategori() != null ? tr.getJenisKategori().getLabel() : "";
                String jumlah = String.valueOf(tr.getJumlah());
                String tugasTerkait = tr.getJudulTugas() != null ? tr.getJudulTugas() : "";
                String catatan = tr.getCatatan() != null ? tr.getCatatan() : "";

                writer.write(escapeCsv(tanggal) + ","
                        + escapeCsv(kategori) + ","
                        + escapeCsv(jenis) + ","
                        + escapeCsv(jumlah) + ","
                        + escapeCsv(tugasTerkait) + ","
                        + escapeCsv(catatan));
                writer.newLine();
            }
        }
    }

    private String escapeCsv(String nilai) {
        if (nilai == null) {
            return "";
        }
        boolean perluKutip = nilai.contains(",") || nilai.contains("\"")
                || nilai.contains("\n") || nilai.contains("\r");
        if (!perluKutip) {
            return nilai;
        }
        return "\"" + nilai.replace("\"", "\"\"") + "\"";
    }
}