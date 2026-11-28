package com.dompetdeadline.view;

import java.awt.AWTException;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import javax.swing.JOptionPane;
import javax.swing.Timer;

import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.DompetService;

public class DeadlineReminderManager {
    private static final int INTERVAL_MS = 60_000;

    private final DompetService service;
    private final Component parentComponent;
    private final Supplier<List<Tugas>> tugasSupplier;
    private final Set<String> sudahDinotifikasi = new HashSet<>();

    private Timer timer;
    private TrayIcon trayIcon;

    public DeadlineReminderManager(DompetService service, Component parentComponent,
                                   Supplier<List<Tugas>> tugasSupplier) {
        this.service = service;
        this.parentComponent = parentComponent;
        this.tugasSupplier = tugasSupplier;
        inisialisasiTray();
    }

    private void inisialisasiTray() {
        if (!SystemTray.isSupported()) {
            return;
        }
        try {
            SystemTray tray = SystemTray.getSystemTray();
            Image icon = buatIkonSederhana();
            trayIcon = new TrayIcon(icon, "Dompet Deadline");
            trayIcon.setImageAutoSize(true);
            tray.add(trayIcon);
        } catch (AWTException | SecurityException e) {
            trayIcon = null;
        }
    }

    public void start() {
        if (timer != null && timer.isRunning()) {
            return;
        }
        timer = new Timer(INTERVAL_MS, e -> periksaSekarang());
        timer.setRepeats(true);
        timer.start();
    }

    public void periksaSekarang() {
        List<Tugas> daftarTugas = tugasSupplier.get();
        List<Tugas> mendesak = service.ambilTugasMendesak24Jam(daftarTugas, LocalDateTime.now());

        List<Tugas> belumDiingatkan = new ArrayList<>();
        for (Tugas t : mendesak) {
            String kunci = t.getId() + "|" + t.getTenggat();
            if (sudahDinotifikasi.add(kunci)) {
                belumDiingatkan.add(t);
            }
        }

        if (belumDiingatkan.isEmpty()) {
            return;
        }

        StringBuilder pesan = new StringBuilder();
        for (int i = 0; i < belumDiingatkan.size(); i++) {
            Tugas t = belumDiingatkan.get(i);
            if (i > 0) {
                pesan.append("\n");
            }
            pesan.append("- ")
                    .append(t.getJudul())
                    .append(" (")
                    .append(t.getMataKuliah())
                    .append(") - Tenggat: ")
                    .append(FormatUtil.formatTenggat(t.getTenggat()));
        }

        if (trayIcon != null) {
            trayIcon.displayMessage(
                    "Pengingat Tenggat <= 24 Jam",
                    pesan.toString(),
                    TrayIcon.MessageType.WARNING
            );
        } else {
            JOptionPane.showMessageDialog(
                    parentComponent,
                    "Tugas berikut memiliki tenggat dalam 24 jam:\n\n" + pesan,
                    "Pengingat Tenggat",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
        }
        if (trayIcon != null && SystemTray.isSupported()) {
            SystemTray.getSystemTray().remove(trayIcon);
            trayIcon = null;
        }
    }

    private Image buatIkonSederhana() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(30, 64, 175));
        g2.fillOval(1, 1, 14, 14);
        g2.setColor(Color.WHITE);
        g2.fillRect(7, 4, 2, 5);
        g2.fillRect(7, 10, 2, 2);
        g2.dispose();
        return img;
    }
}