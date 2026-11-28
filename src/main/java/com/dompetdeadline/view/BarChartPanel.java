package com.dompetdeadline.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

public class BarChartPanel extends JPanel {
    private static final Color[] PALETTE = {
            new Color(33, 102, 172),
            new Color(67, 147, 195),
            new Color(45, 134, 89),
            new Color(217, 95, 2),
            new Color(117, 112, 179),
            new Color(231, 41, 138)
    };

    private Map<String, Long> data = new LinkedHashMap<>();
    private String judul = "Pengeluaran per Kategori";

    public BarChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(560, 280));
    }

    public void setChartData(String judul, Map<String, Long> dataBaru) {
        this.judul = judul != null ? judul : "Pengeluaran per Kategori";
        this.data = dataBaru != null ? new LinkedHashMap<>(dataBaru) : new LinkedHashMap<>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            // Judul grafik
            g2.setColor(new Color(30, 41, 59));
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString(judul, 18, 24);

            if (data.isEmpty()) {
                g2.setColor(new Color(100, 116, 139));
                g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
                String kosong = "Belum ada pengeluaran pada bulan yang dipilih.";
                FontMetrics fm = g2.getFontMetrics();
                int x = (width - fm.stringWidth(kosong)) / 2;
                int y = height / 2;
                g2.drawString(kosong, Math.max(16, x), y);
                return;
            }

            int padLeft = 86;
            int padRight = 24;
            int padTop = 48;
            int padBottom = 56;

            int chartWidth = Math.max(120, width - padLeft - padRight);
            int chartHeight = Math.max(80, height - padTop - padBottom);
            int axisYBottom = padTop + chartHeight;

            long maxVal = 0L;
            for (long val : data.values()) {
                if (val > maxVal) {
                    maxVal = val;
                }
            }
            long niceMax = hitungBatasAtasRapi(maxVal);

            // Garis bantu horizontal dan label sumbu Y
            Font labelFont = new Font("SansSerif", Font.PLAIN, 11);
            g2.setFont(labelFont);
            FontMetrics fmLabel = g2.getFontMetrics();

            int jumlahGrid = 4;
            for (int i = 0; i <= jumlahGrid; i++) {
                long tickVal = (niceMax * i) / jumlahGrid;
                int y = axisYBottom - (int) ((double) i / jumlahGrid * chartHeight);

                g2.setColor(new Color(226, 232, 240));
                g2.drawLine(padLeft, y, padLeft + chartWidth, y);

                String tickText = FormatUtil.formatRupiahRingkas(tickVal);
                int textW = fmLabel.stringWidth(tickText);
                g2.setColor(new Color(71, 85, 105));
                g2.drawString(tickText, padLeft - textW - 8, y + (fmLabel.getAscent() / 2) - 1);
            }

            // Sumbu X dan Y utama
            g2.setColor(new Color(100, 116, 139));
            g2.drawLine(padLeft, padTop, padLeft, axisYBottom);
            g2.drawLine(padLeft, axisYBottom, padLeft + chartWidth, axisYBottom);

            // Gambar batang per kategori
  List<String> kategoriList = new ArrayList<>(data.keySet());
            int count = kategoriList.size();
            double slotWidth = (double) chartWidth / count;
            int barWidth = Math.max(16, Math.min(64, (int) (slotWidth * 0.58)));

            for (int i = 0; i < count; i++) {
                String kategori = kategoriList.get(i);
                long nilai = data.get(kategori);

                int centerX = padLeft + (int) ((i + 0.5) * slotWidth);
                int barX = centerX - (barWidth / 2);
                int barH = (int) Math.round(((double) nilai / niceMax) * chartHeight);
                int barY = axisYBottom - barH;

                g2.setColor(PALETTE[i % PALETTE.length]);
                g2.fillRoundRect(barX, barY, barWidth, barH, 6, 6);

                // Nilai di atas batang (terpotong aman jika ruang sempit)
                g2.setColor(new Color(15, 23, 42));
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                FontMetrics fmVal = g2.getFontMetrics();
                String valText = truncateText(FormatUtil.formatRupiahRingkas(nilai), fmVal, (int) slotWidth - 4);
                int valX = centerX - (fmVal.stringWidth(valText) / 2);
                g2.drawString(valText, valX, Math.max(padTop - 4, barY - 6));

                // Label kategori di bawah sumbu X (tidak bertumpuk)
                g2.setFont(labelFont);
                g2.setColor(new Color(30, 41, 59));
                String katText = truncateText(kategori, fmLabel, (int) slotWidth - 8);
                int katX = centerX - (fmLabel.stringWidth(katText) / 2);
                g2.drawString(katText, katX, axisYBottom + 18);
            }
        } finally {
            g2.dispose();
        }
    }

    private long hitungBatasAtasRapi(long maxVal) {
        if (maxVal <= 0) {
            return 100_000L;
        }
        long step = 10_000L;
        if (maxVal > 10_000_000L) {
            step = 1_000_000L;
        } else if (maxVal > 1_000_000L) {
            step = 200_000L;
        } else if (maxVal > 200_000L) {
            step = 50_000L;
        }
        return ((maxVal + step - 1) / step) * step;
    }

    private String truncateText(String text, FontMetrics fm, int maxWidth) {
        if (text == null || maxWidth <= 12) {
            return "";
        }
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int ellipsisWidth = fm.stringWidth(ellipsis);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            if (fm.stringWidth(sb.toString() + text.charAt(i)) + ellipsisWidth > maxWidth) {
                break;
            }
            sb.append(text.charAt(i));
        }
        return sb.length() > 0 ? sb + ellipsis : ellipsis;
    }
}