package com.dompetdeadline.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.CsvExportService;
import com.dompetdeadline.service.DompetService;

public class MainFrame extends JFrame {
    private final DompetService service;
    private final CsvExportService csvExportService;

    private final DashboardPanel dashboardPanel;
    private final TransaksiPanel transaksiPanel;
    private final TugasPanel tugasPanel;
    private final JLabel lblStatus = new JLabel("Siap.");
    private final DeadlineReminderManager reminderManager;

    private List<Transaksi> cacheTransaksi = new ArrayList<>();
    private List<Tugas> cacheTugas = new ArrayList<>();

    public MainFrame(DompetService service, CsvExportService csvExportService) {
        super("Dompet Deadline - Keuangan & Tenggat Tugas Mahasiswa");
        this.service = service;
        this.csvExportService = csvExportService;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(860, 580));
        setPreferredSize(new Dimension(1040, 680));
        setLayout(new BorderLayout());

        setJMenuBar(buatMenuBar());

        dashboardPanel = new DashboardPanel(service);
        transaksiPanel = new TransaksiPanel(service, this::muatUlangSemuaData, this::setStatus);
        tugasPanel = new TugasPanel(service, this::muatUlangSemuaData, this::setStatus);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Transaksi", transaksiPanel);
        tabs.addTab("Tugas", tugasPanel);
        add(tabs, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        lblStatus.setForeground(new Color(51, 65, 85));
        statusBar.add(lblStatus, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);

        reminderManager = new DeadlineReminderManager(service, this, () -> cacheTugas);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                reminderManager.stop();
            }
        });

        pack();
        setLocationRelativeTo(null);

        muatUlangSemuaData();
        reminderManager.start();
    }

    private JMenuBar buatMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuFile = new JMenu("File");
        JMenuItem itemEksporCsv = new JMenuItem("Ekspor Transaksi ke CSV...");
        JMenuItem itemRefresh = new JMenuItem("Muat Ulang Data");
        JMenuItem itemKeluar = new JMenuItem("Keluar");

        itemEksporCsv.addActionListener(e -> eksporTransaksiCsv());
        itemRefresh.addActionListener(e -> muatUlangSemuaData());
        itemKeluar.addActionListener(e -> {
            reminderManager.stop();
            dispose();
        });

        menuFile.add(itemEksporCsv);
        menuFile.add(itemRefresh);
        menuFile.addSeparator();
        menuFile.add(itemKeluar);

        JMenu menuBantuan = new JMenu("Bantuan");
        JMenuItem itemTentang = new JMenuItem("Tentang Dompet Deadline");
        itemTentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Dompet Deadline v1.0.0\n"
                        + "Aplikasi manajemen keuangan dan tenggat tugas kuliah untuk mahasiswa.\n\n"
                        + "Lokasi database SQLite:\n"
                        + System.getProperty("user.home") + File.separator + ".dompet-deadline"
                        + File.separator + "dompet_deadline.db",
                "Tentang Aplikasi",
                JOptionPane.INFORMATION_MESSAGE));
        menuBantuan.add(itemTentang);

        menuBar.add(menuFile);
        menuBar.add(menuBantuan);
        return menuBar;
    }

    private void muatUlangSemuaData() {
        setStatus("Memuat data dari database...");
        new SwingWorker<SnapshotData, Void>() {
            @Override
            protected SnapshotData doInBackground() throws Exception {
                List<Kategori> kategori = service.ambilSemuaKategori();
                List<Tugas> tugas = service.ambilSemuaTugas();
                List<Transaksi> transaksi = service.ambilSemuaTransaksi();
                return new SnapshotData(kategori, tugas, transaksi);
            }

            @Override
            protected void done() {
                try {
                    SnapshotData snap = get();
                    cacheTugas = snap.tugas;
                    cacheTransaksi = snap.transaksi;

                    dashboardPanel.updateData(snap.transaksi, snap.tugas);
                    transaksiPanel.setData(snap.transaksi, snap.kategori, snap.tugas);
                    tugasPanel.setData(snap.tugas);

                    setStatus("Data berhasil dimuat (" + snap.transaksi.size()
                            + " transaksi, " + snap.tugas.size() + " tugas).");
                    reminderManager.periksaSekarang();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Gagal memuat data dari database: " + cause.getMessage(),
                            "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                    setStatus("Gagal memuat data.");
                }
            }
        }.execute();
    }

    private void eksporTransaksiCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Ekspor Transaksi CSV");
        chooser.setSelectedFile(new File("dompet_deadline_transaksi.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }
        if (file.exists()) {
            int timpa = JOptionPane.showConfirmDialog(this,
                    "Berkas \"" + file.getName() + "\" sudah ada. Timpa berkas lama?",
                    "Konfirmasi Timpa Berkas",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (timpa != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Path targetPath = file.toPath();
        List<Transaksi> salinanTransaksi = new ArrayList<>(cacheTransaksi);
        setStatus("Mengekspor transaksi ke CSV...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                csvExportService.eksporTransaksi(salinanTransaksi, targetPath);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    setStatus("Berhasil mengekspor " + salinanTransaksi.size() + " transaksi ke " + targetPath.getFileName());
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Ekspor CSV berhasil disimpan di:\n" + targetPath.toAbsolutePath(),
                            "Ekspor CSV Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Gagal mengekspor CSV: " + cause.getMessage(),
                            "Ekspor Gagal", JOptionPane.ERROR_MESSAGE);
                    setStatus("Ekspor CSV gagal.");
                }
            }
        }.execute();
    }

    private void setStatus(String pesan) {
        lblStatus.setText(pesan);
    }

    private static class SnapshotData {
        final List<Kategori> kategori;
        final List<Tugas> tugas;
        final List<Transaksi> transaksi;

        SnapshotData(List<Kategori> kategori, List<Tugas> tugas, List<Transaksi> transaksi) {
            this.kategori = kategori;
            this.tugas = tugas;
            this.transaksi = transaksi;
        }
    }
}