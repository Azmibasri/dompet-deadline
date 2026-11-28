package com.dompetdeadline.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.DompetService;

public class TugasPanel extends JPanel {
    private final DompetService service;
    private final Runnable onDataChanged;
    private final Consumer<String> onStatus;

    private final TugasTableModel tableModel;
    private final JTable table;

    public TugasPanel(DompetService service, Runnable onDataChanged, Consumer<String> onStatus) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        this.onStatus = onStatus;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnTambah = new JButton("Tambah Tugas");
        JButton btnUbah = new JButton("Ubah Tugas");
        JButton btnSelesai = new JButton("Tandai Selesai / Aktif");
        JButton btnHapus = new JButton("Hapus Tugas");

        btnTambah.addActionListener(e -> bukaDialogTugas(null));
        btnUbah.addActionListener(e -> ubahTugasTerpilih());
        btnSelesai.addActionListener(e -> toggleSelesaiTerpilih());
        btnHapus.addActionListener(e -> hapusTugasTerpilih());

        toolbar.add(btnTambah);
        toolbar.add(btnUbah);
        toolbar.add(btnSelesai);
        toolbar.add(btnHapus);
        add(toolbar, BorderLayout.NORTH);

        tableModel = new TugasTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.setRowSorter(new TableRowSorter<>(tableModel));

        pasangRendererTabel();
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void setData(List<Tugas> daftarTugas) {
        tableModel.setRows(daftarTugas != null ? daftarTugas : new ArrayList<>());
    }

    private void pasangRendererTabel() {
        DefaultTableCellRenderer tenggatRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (value instanceof LocalDateTime) {
                    setText(FormatUtil.formatTenggat((LocalDateTime) value));
                }
                return this;
            }
        };

        DefaultTableCellRenderer prioritasRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected && value != null) {
                    String teks = value.toString();
                    if ("Tinggi".equals(teks)) {
                        setForeground(new Color(185, 28, 28));
                    } else if ("Sedang".equals(teks)) {
                        setForeground(new Color(180, 83, 9));
                    } else {
                        setForeground(new Color(30, 64, 175));
                    }
                }
                return this;
            }
        };

        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected && value != null) {
                    if ("Selesai".equals(value.toString())) {
                        setForeground(new Color(22, 101, 52));
                    } else {
                        setForeground(new Color(30, 41, 59));
                    }
                }
                return this;
            }
        };

        DefaultTableCellRenderer biayaRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.RIGHT);
                if (value instanceof Long) {
                    setText(FormatUtil.formatRupiah((Long) value));
                }
                return this;
            }
        };

        table.getColumnModel().getColumn(2).setCellRenderer(tenggatRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(prioritasRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(statusRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(biayaRenderer);
    }

    private Tugas ambilTugasTerpilih() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return tableModel.getRowAt(table.convertRowIndexToModel(viewRow));
    }

    private void ubahTugasTerpilih() {
        Tugas terpilih = ambilTugasTerpilih();
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris tugas pada tabel terlebih dahulu untuk diubah.",
                    "Belum Ada Pilihan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        bukaDialogTugas(terpilih);
    }

    private void toggleSelesaiTerpilih() {
        Tugas terpilih = ambilTugasTerpilih();
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris tugas terlebih dahulu untuk mengubah status selesainya.",
                    "Belum Ada Pilihan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        boolean statusBaru = !terpilih.isSelesai();
        jalankanDiWorker("Memperbarui status tugas...", () -> {
            service.ubahStatusSelesai(terpilih.getId(), statusBaru);
            return statusBaru
                    ? "Tugas '" + terpilih.getJudul() + "' ditandai selesai."
                    : "Tugas '" + terpilih.getJudul() + "' diaktifkan kembali.";
        });
    }

    private void hapusTugasTerpilih() {
        Tugas terpilih = ambilTugasTerpilih();
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris tugas terlebih dahulu untuk dihapus.",
                    "Belum Ada Pilihan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus tugas \"" + terpilih.getJudul() + "\"?\n"
                        + "(Riwayat transaksi keuangan yang terkait tidak akan ikut terhapus.)",
                "Konfirmasi Hapus Tugas",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        jalankanDiWorker("Menghapus tugas...", () -> {
            service.hapusTugas(terpilih.getId());
            return "Tugas berhasil dihapus.";
        });
    }

    private void bukaDialogTugas(Tugas editTarget) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        String judulDialog = editTarget == null ? "Tambah Tugas" : "Ubah Tugas";
        JDialog dialog = new JDialog(owner, judulDialog, true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String defaultTenggat = FormatUtil.formatTenggatInput(
                editTarget != null ? editTarget.getTenggat() : LocalDateTime.now().plusDays(2).withHour(23).withMinute(59));

        JTextField txtJudul = new JTextField(editTarget != null ? editTarget.getJudul() : "", 22);
        JTextField txtMatkul = new JTextField(editTarget != null ? editTarget.getMataKuliah() : "", 22);
        JTextField txtTenggat = new JTextField(defaultTenggat, 22);
        JComboBox<Prioritas> cmbPrioritas = new JComboBox<>(Prioritas.values());
        cmbPrioritas.setSelectedItem(editTarget != null ? editTarget.getPrioritas() : Prioritas.SEDANG);

        tambahBarisForm(form, gbc, 0, "Judul Tugas:", txtJudul);
        tambahBarisForm(form, gbc, 1, "Mata Kuliah:", txtMatkul);
        tambahBarisForm(form, gbc, 2, "Tenggat (YYYY-MM-DD HH:mm):", txtTenggat);
        tambahBarisForm(form, gbc, 3, "Prioritas:", cmbPrioritas);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnBatal = new JButton("Batal");
        JButton btnSimpan = new JButton("Simpan");
        btnBatal.addActionListener(e -> dialog.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String judul = txtJudul.getText().trim();
                String matkul = txtMatkul.getText().trim();
                LocalDateTime tenggat = FormatUtil.parseTenggat(txtTenggat.getText());
                Prioritas prioritas = (Prioritas) cmbPrioritas.getSelectedItem();

                if (editTarget == null) {
                    Tugas baru = new Tugas(judul, matkul, tenggat, prioritas);
                    service.validasiTugas(baru);
                    dialog.dispose();
                    jalankanDiWorker("Menyimpan tugas...", () -> {
                        service.tambahTugas(baru);
                        return "Tugas '" + judul + "' berhasil ditambahkan.";
                    });
                } else {
                    Tugas ubah = new Tugas(editTarget.getId(), judul, matkul, tenggat, prioritas, editTarget.isSelesai());
                    service.validasiTugas(ubah);
                    dialog.dispose();
                    jalankanDiWorker("Memperbarui tugas...", () -> {
                        service.perbaruiTugas(ubah);
                        return "Tugas '" + judul + "' berhasil diperbarui.";
                    });
                }
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            }
        });

        panelTombol.add(btnBatal);
        panelTombol.add(btnSimpan);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(panelTombol, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(btnSimpan);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void tambahBarisForm(JPanel form, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        JLabel label = new JLabel(labelText);
        label.setLabelFor(field);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        form.add(field, gbc);
    }

    private void jalankanDiWorker(String pesanProses, DbAction aksi) {
        onStatus.accept(pesanProses);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return aksi.run();
            }

            @Override
            protected void done() {
                try {
                    String pesanSukses = get();
                    onStatus.accept(pesanSukses);
                    onDataChanged.run();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(TugasPanel.this,
                            cause.getMessage(),
                            "Gagal Memproses Data", JOptionPane.ERROR_MESSAGE);
                    onStatus.accept("Gagal: " + cause.getMessage());
                }
            }
        }.execute();
    }

    @FunctionalInterface
    private interface DbAction {
        String run() throws Exception;
    }

    private static class TugasTableModel extends AbstractTableModel {
        private final String[] columns = {"Judul", "Mata Kuliah", "Tenggat", "Prioritas", "Status", "Total Biaya"};
        private List<Tugas> rows = new ArrayList<>();

        public void setRows(List<Tugas> rows) {
            this.rows = new ArrayList<>(rows);
            fireTableDataChanged();
        }

        public Tugas getRowAt(int rowIndex) {
            return rows.get(rowIndex);
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 2) return LocalDateTime.class;
            if (columnIndex == 5) return Long.class;
            return String.class;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Tugas t = rows.get(rowIndex);
            switch (columnIndex) {
                case 0: return t.getJudul();
                case 1: return t.getMataKuliah();
                case 2: return t.getTenggat();
                case 3: return t.getPrioritas().getLabel();
                case 4: return t.isSelesai() ? "Selesai" : "Aktif";
                case 5: return t.getTotalBiaya();
                default: return "";
            }
        }
    }
}