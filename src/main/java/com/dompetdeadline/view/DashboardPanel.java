package com.dompetdeadline.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;

import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.DompetService;

public class DashboardPanel extends JPanel {
    private final DompetService service;

    private final JLabel lblSisaUang = new JLabel("Rp 0");
    private final JLabel lblDetailArus = new JLabel("Masuk: Rp 0 | Keluar: Rp 0");
    private final JLabel lblBiayaTugasAktif = new JLabel("Rp 0");
    private final JLabel lblJumlahTugasAktif = new JLabel("0 tugas belum selesai");

    private final JPanel panelTenggatList = new JPanel();
    private final JComboBox<YearMonthOption> cmbBulanGrafik = new JComboBox<>();
    private final BarChartPanel barChartPanel = new BarChartPanel();

    private List<Transaksi> daftarTransaksi = new ArrayList<>();
    private boolean sedangUpdateBulan = false;

    public DashboardPanel(DompetService service) {
        this.service = service;

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Bagian atas: 3 kartu ringkasan keuangan & tugas
        JPanel panelKartu = new JPanel(new GridLayout(1, 3, 12, 12));
        panelKartu.add(buatKartu("Sisa Uang Bulan Berjalan", lblSisaUang, lblDetailArus, new Color(30, 64, 175)));
        panelKartu.add(buatKartu("Total Biaya Tugas Aktif", lblBiayaTugasAktif,
                new JLabel("Akumulasi pengeluaran tugas belum selesai"), new Color(180, 83, 9)));
        panelKartu.add(buatKartu("Status Tugas Kuliah", lblJumlahTugasAktif,
                new JLabel("Pantau 3 tenggat terdekat di bawah"), new Color(22, 101, 52)));
        add(panelKartu, BorderLayout.NORTH);

        // Bagian kiri bawah: 3 tenggat terdekat yang belum selesai
        JPanel panelKiri = new JPanel(new BorderLayout(8, 8));
        panelKiri.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        panelKiri.setBackground(Color.WHITE);

        JLabel judulTenggat = new JLabel("Tiga Tenggat Terdekat (Belum Selesai)");
        judulTenggat.setFont(new Font("SansSerif", Font.BOLD, 14));
        judulTenggat.setForeground(new Color(15, 23, 42));
        panelKiri.add(judulTenggat, BorderLayout.NORTH);

        panelTenggatList.setLayout(new BoxLayout(panelTenggatList, BoxLayout.Y_AXIS));
        panelTenggatList.setBackground(Color.WHITE);
        JScrollPane scrollTenggat = new JScrollPane(panelTenggatList);
        scrollTenggat.setBorder(BorderFactory.createEmptyBorder());
        panelKiri.add(scrollTenggat, BorderLayout.CENTER);
        panelKiri.setPreferredSize(new Dimension(320, 280));

        // Bagian kanan bawah: Pemilih bulan + Grafik Batang paintComponent
        JPanel panelKanan = new JPanel(new BorderLayout(8, 8));
        panelKanan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        panelKanan.setBackground(Color.WHITE);

        JPanel headerGrafik = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        headerGrafik.setBackground(Color.WHITE);
        JLabel lblPilihBulan = new JLabel("Bulan Grafik:");
        lblPilihBulan.setLabelFor(cmbBulanGrafik);
        headerGrafik.add(lblPilihBulan);
        headerGrafik.add(cmbBulanGrafik);

        cmbBulanGrafik.addActionListener(e -> {
            if (!sedangUpdateBulan) {
                perbaruiGrafik();
            }
        });

        panelKanan.add(headerGrafik, BorderLayout.NORTH);
        panelKanan.add(barChartPanel, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelKiri, panelKanan);
        splitPane.setResizeWeight(0.36);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        add(splitPane, BorderLayout.CENTER);
    }

    public void updateData(List<Transaksi> transaksi, List<Tugas> tugas) {
        this.daftarTransaksi = transaksi != null ? new ArrayList<>(transaksi) : new ArrayList<>();
        List<Tugas> daftarTugas = tugas != null ? tugas : new ArrayList<>();

        YearMonth bulanSekarang = YearMonth.now();
        long masuk = service.hitungTotalPemasukanBulan(daftarTransaksi, bulanSekarang);
        long keluar = service.hitungTotalPengeluaranBulan(daftarTransaksi, bulanSekarang);
        long sisa = masuk - keluar;

        lblSisaUang.setText(FormatUtil.formatRupiah(sisa));
        lblSisaUang.setForeground(sisa < 0 ? new Color(185, 28, 28) : new Color(30, 64, 175));
        lblDetailArus.setText("Masuk: " + FormatUtil.formatRupiah(masuk)
                + " | Keluar: " + FormatUtil.formatRupiah(keluar));

        long biayaAktif = service.hitungTotalBiayaTugasAktif(daftarTugas);
        lblBiayaTugasAktif.setText(FormatUtil.formatRupiah(biayaAktif));

        long jumlahAktif = daftarTugas.stream().filter(t -> !t.isSelesai()).count();
        lblJumlahTugasAktif.setText(jumlahAktif + " tugas aktif");

        perbaruiDaftarTenggat(service.ambilTigaTenggatTerdekat(daftarTugas));
        perbaruiOpsiBulan(bulanSekarang);
        perbaruiGrafik();
    }

    private void perbaruiDaftarTenggat(List<Tugas> topTiga) {
        panelTenggatList.removeAll();
        if (topTiga.isEmpty()) {
            JLabel kosong = new JLabel("Tidak ada tugas aktif saat ini.");
            kosong.setForeground(new Color(100, 116, 139));
            kosong.setBorder(BorderFactory.createEmptyBorder(16, 4, 4, 4));
            panelTenggatList.add(kosong);
        } else {
            for (Tugas t : topTiga) {
                JPanel item = new JPanel();
                item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
                item.setAlignmentX(Component.LEFT_ALIGNMENT);
                item.setBackground(new Color(248, 250, 252));
                item.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240)),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));

                JLabel lblJudul = new JLabel(t.getJudul() + " (" + t.getMataKuliah() + ")");
                lblJudul.setFont(new Font("SansSerif", Font.BOLD, 13));
                lblJudul.setForeground(new Color(15, 23, 42));

                JLabel lblMeta = new JLabel("Tenggat: " + FormatUtil.formatTenggat(t.getTenggat())
                        + " | Prioritas: " + t.getPrioritas().getLabel());
                lblMeta.setFont(new Font("SansSerif", Font.PLAIN, 12));
                lblMeta.setForeground(new Color(71, 85, 105));

                JLabel lblBiaya = new JLabel("Biaya tercatat: " + FormatUtil.formatRupiah(t.getTotalBiaya()));
                lblBiaya.setFont(new Font("SansSerif", Font.PLAIN, 12));
                lblBiaya.setForeground(new Color(30, 64, 175));

                item.add(lblJudul);
                item.add(Box.createVerticalStrut(3));
                item.add(lblMeta);
                item.add(Box.createVerticalStrut(2));
                item.add(lblBiaya);

                panelTenggatList.add(item);
                panelTenggatList.add(Box.createVerticalStrut(8));
            }
        }
        panelTenggatList.revalidate();
        panelTenggatList.repaint();
    }

    private void perbaruiOpsiBulan(YearMonth bulanDefault) {
        YearMonthOption pilihanSebelumnya = (YearMonthOption) cmbBulanGrafik.getSelectedItem();
        YearMonth targetTerpilih = pilihanSebelumnya != null ? pilihanSebelumnya.bulan : bulanDefault;

        Set<YearMonth> daftarBulan = new TreeSet<>(Collections.reverseOrder());
        daftarBulan.add(bulanDefault);
        for (Transaksi tr : daftarTransaksi) {
            if (tr.getTanggal() != null) {
                daftarBulan.add(YearMonth.from(tr.getTanggal()));
            }
        }

        sedangUpdateBulan = true;
        DefaultComboBoxModel<YearMonthOption> model = new DefaultComboBoxModel<>();
        YearMonthOption terpilih = null;
        for (YearMonth ym : daftarBulan) {
            YearMonthOption opt = new YearMonthOption(ym);
            model.addElement(opt);
            if (ym.equals(targetTerpilih)) {
                terpilih = opt;
            }
        }
        cmbBulanGrafik.setModel(model);
        if (terpilih != null) {
            cmbBulanGrafik.setSelectedItem(terpilih);
        }
        sedangUpdateBulan = false;
    }

    private void perbaruiGrafik() {
        YearMonthOption selected = (YearMonthOption) cmbBulanGrafik.getSelectedItem();
        YearMonth bulan = selected != null ? selected.bulan : YearMonth.now();
        Map<String, Long> dataGrafik = service.hitungPengeluaranPerKategori(daftarTransaksi, bulan);
        barChartPanel.setChartData("Pengeluaran per Kategori - " + FormatUtil.formatBulan(bulan), dataGrafik);
    }

    private JPanel buatKartu(String judul, JLabel lblUtama, JLabel lblSub, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTitle.setForeground(new Color(71, 85, 105));

        lblUtama.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblUtama.setForeground(accentColor);

        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(new Color(100, 116, 139));

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(6));
        card.add(lblUtama);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSub);
        return card;
    }

    private static class YearMonthOption {
        final YearMonth bulan;

        YearMonthOption(YearMonth bulan) {
            this.bulan = bulan;
        }

        @Override
        public String toString() {
            return FormatUtil.formatBulan(bulan);
        }
    }
}