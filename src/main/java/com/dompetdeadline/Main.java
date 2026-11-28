package com.dompetdeadline;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.dompetdeadline.repository.DatabaseManager;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.CsvExportService;
import com.dompetdeadline.service.DompetService;
import com.dompetdeadline.view.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan Look & Feel default jika tema sistem tidak tersedia
            }

            try {
                DatabaseManager dbManager = new DatabaseManager();
                dbManager.initializeDatabase();

                KategoriRepository kategoriRepo = new KategoriRepository(dbManager);
                TugasRepository tugasRepo = new TugasRepository(dbManager);
                TransaksiRepository transaksiRepo = new TransaksiRepository(dbManager);

                DompetService dompetService = new DompetService(kategoriRepo, tugasRepo, transaksiRepo);
                CsvExportService csvExportService = new CsvExportService();

                MainFrame frame = new MainFrame(dompetService, csvExportService);
                frame.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Gagal memulai aplikasi Dompet Deadline:\n" + ex.getMessage(),
                        "Kesalahan Inisialisasi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}