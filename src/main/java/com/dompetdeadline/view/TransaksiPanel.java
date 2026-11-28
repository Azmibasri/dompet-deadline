package com.dompetdeadline.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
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

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.DompetService;

public class TransaksiPanel extends JPanel {
    private final DompetService service;
    private final Runnable onDataChanged;
    private final Consumer<String> onStatus;

    private final TransaksiTableModel tableModel;
    private final JTable table;
    private List<Kategori> daftarKategori = new ArrayList<>();
    private List<Tugas> daftarTugas = new ArrayList<>();

    public TransaksiPanel(DompetService service, Runnable onDataChanged, Consumer<String> onStatus) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        this.onStatus = onStatus;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Toolbar atas dengan tombol kata kerja
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnTambah = new JButton("Tambah Transaksi");
        JButton btnUbah = new JButton("Ubah Transaksi");
        JButton btnHapus = new JButton("Hapus Transaksi");
        JButton btnKategori = new JButton("Tambah Kategori");

        btnTambah.addActionListener(e -> bukaDialogTransaksi(null));
        btnUbah.addActionListener(e -> ubahTransaksiTerpilih());
        btnHapus.addActionListener(e -> hapusTransaksiTerpilih());
        btnKategori.addActionListener(e -> bukaDialogKategori());

        toolbar.add(btnTambah);
        toolbar.add(btnUbah);
        toolbar.add(btnHapus);
        toolbar.add(btnKategori);
        add(toolbar, BorderLayout.NORTH);

        // Tabel transaksi yang dapat diurutkan
        tableModel = new TransaksiTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(false);

        TableRowSorter<TransaksiTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        pasangRendererTabel();
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void setData(List<Transaksi> transaksi, List<Kategori> kategori, List<Tugas> tugas) {
        this.daftarKategori = kategori != null ? new ArrayList<>(kategori) : new ArrayList<>();
        this.daftarTugas = tugas != null ? new ArrayList<>(tugas) : new ArrayList<>();
        tableModel.setRows(transaksi != null ? transaksi : new ArrayList<>());
    }

    private void pasangRendererTabel() {
        DefaultTableCellRenderer dateRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (value instanceof LocalDate) {
                    setText(FormatUtil.formatTanggal((LocalDate) value));
                }
                return this;
            }
        };

        DefaultTableCellRenderer rupiahRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.RIGHT);
                if (value instanceof Long) {
                    setText(FormatUtil.formatRupiah((Long) value));
                }
                if (!isSelected) {
                    int modelRow = tbl.convertRowIndexToModel(row);
                    Transaksi tr = tableModel.getRowAt(modelRow);
                    if (tr.getJenisKategori() == JenisTransaksi.PEMASUKAN) {
                        setForeground(new Color(22, 101, 52));
                    } else {
                        setForeground(new Color(153, 27, 27));
                    }
                }
                return this;
            }
        };

        table.getColumnModel().getColumn(0).setCellRenderer(dateRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(rupiahRenderer);
    }

    private Transaksi ambilTransaksiTerpilih() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        return tableModel.getRowAt(modelRow);
    }

    private void ubahTransaksiTerpilih() {
        Transaksi terpilih = ambilTransaksiTerpilih();
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris transaksi pada tabel terlebih dahulu untuk diubah.",
                    "Belum Ada Pilihan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        bukaDialogTransaksi(terpilih);
    }

    private void hapusTransaksiTerpilih() {
        Transaksi terpilih = ambilTransaksiTerpilih();
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris transaksi pada tabel terlebih dahulu untuk dihapus.",
                    "Belum Ada Pilihan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus transaksi \"" + terpilih.getNamaKategori() + "\" sebesar "
                        + FormatUtil.formatRupiah(terpilih.getJumlah()) + "?",
                "Konfirmasi Hapus Transaksi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        jalankanDiWorker("Menghapus transaksi...", () -> {
            service.hapusTransaksi(terpilih.getId());
            return "Transaksi berhasil dihapus.";
        });
    }

    private void bukaDialogTransaksi(Transaksi editTarget) {
        if (daftarKategori.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada kategori tersedia. Tambahkan kategori terlebih dahulu lewat tombol 'Tambah Kategori'.",
                    "Kategori Kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        String judulDialog = editTarget == null ? "Tambah Transaksi" : "Ubah Transaksi";
        JDialog dialog = new JDialog(owner, judulDialog, true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtTanggal = new JTextField(
                editTarget != null ? editTarget.getTanggal().toString() : LocalDate.now().toString(), 20);
        JTextField txtJumlah = new JTextField(
                editTarget != null ? String.valueOf(editTarget.getJumlah()) : "", 20);

        DefaultComboBoxModel<Kategori> katModel = new DefaultComboBoxModel<>();
        for (Kategori k : daftarKategori) {
            katModel.addElement(k);
        }
        JComboBox<Kategori> cmbKategori = new JComboBox<>(katModel);
        if (editTarget != null) {
            for (Kategori k : daftarKategori) {
                if (k.getId() == editTarget.getKategoriId()) {
                    cmbKategori.setSelectedItem(k);
                    break;
                }
            }
        }

        DefaultComboBoxModel<TugasOption> tugasModel = new DefaultComboBoxModel<>();
        tugasModel.addElement(new TugasOption(null));
        for (Tugas t : daftarTugas) {
            tugasModel.addElement(new TugasOption(t));
        }
        JComboBox<TugasOption> cmbTugas = new JComboBox<>(tugasModel);
        if (editTarget != null && editTarget.getTugasId() != null) {
            for (int i = 0; i < tugasModel.getSize(); i++) {
                TugasOption opt = tugasModel.getElementAt(i);
                if (opt.tugas != null && opt.tugas.getId() == editTarget.getTugasId()) {
                    cmbTugas.setSelectedIndex(i);
                    break;
                }
            }
        }

        JTextField txtCatatan = new JTextField(editTarget != null ? editTarget.getCatatan() : "", 20);

        tambahBarisForm(form, gbc, 0, "Tanggal (YYYY-MM-DD):", txtTanggal);
        tambahBarisForm(form, gbc, 1, "Jumlah (Rupiah):", txtJumlah);
        tambahBarisForm(form, gbc, 2, "Kategori:", cmbKategori);
        tambahBarisForm(form, gbc, 3, "Tugas Terkait (Opsional):", cmbTugas);
        tambahBarisForm(form, gbc, 4, "Catatan:", txtCatatan);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnBatal = new JButton("Batal");
        JButton btnSimpan = new JButton("Simpan");
        btnBatal.addActionListener(e -> dialog.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                LocalDate tanggal = FormatUtil.parseTanggal(txtTanggal.getText());
                long jumlah = FormatUtil.parseRupiah(txtJumlah.getText());
                Kategori kategori = (Kategori) cmbKategori.getSelectedItem();
                if (kategori == null) {
                    throw new IllegalArgumentException("Pilih kategori transaksi terlebih dahulu.");
                }
                TugasOption tugasOpt = (TugasOption) cmbTugas.getSelectedItem();
                Integer tugasId = (tugasOpt != null && tugasOpt.tugas != null) ? tugasOpt.tugas.getId() : null;
                String catatan = txtCatatan.getText().trim();

                if (editTarget == null) {
                    Transaksi baru = new Transaksi(tanggal, jumlah, kategori.getId(), tugasId, catatan);
                    service.validasiTransaksi(baru);
                    dialog.dispose();
                    jalankanDiWorker("Menyimpan transaksi...", () -> {
                        service.tambahTransaksi(baru);
                        return "Transaksi berhasil ditambahkan.";
                    });
                } else {
                    Transaksi ubah = new Transaksi(editTarget.getId(), tanggal, jumlah, kategori.getId(), tugasId, catatan);
                    service.validasiTransaksi(ubah);
                    dialog.dispose();
                    jalankanDiWorker("Memperbarui transaksi...", () -> {
                        service.perbaruiTransaksi(ubah);
                        return "Transaksi berhasil diperbarui.";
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

    private void bukaDialogKategori() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Tambah Kategori Baru", true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNama = new JTextField(20);
        JComboBox<JenisTransaksi> cmbJenis = new JComboBox<>(JenisTransaksi.values());

        tambahBarisForm(form, gbc, 0, "Nama Kategori:", txtNama);
        tambahBarisForm(form, gbc, 1, "Jenis Kategori:", cmbJenis);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnBatal = new JButton("Batal");
        JButton btnSimpan = new JButton("Simpan");
        btnBatal.addActionListener(e -> dialog.dispose());
        btnSimpan.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            JenisTransaksi jenis = (JenisTransaksi) cmbJenis.getSelectedItem();
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Nama kategori tidak boleh kosong. Contoh: 'Fotokopi' atau 'Honor Asisten'.",
                        "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dialog.dispose();
            jalankanDiWorker("Menyimpan kategori...", () -> {
                service.tambahKategori(nama, jenis);
                return "Kategori '" + nama + "' berhasil ditambahkan.";
            });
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
                    JOptionPane.showMessageDialog(TransaksiPanel.this,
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

    private static class TugasOption {
        final Tugas tugas;

        TugasOption(Tugas tugas) {
            this.tugas = tugas;
        }

        @Override
        public String toString() {
            return tugas == null ? "(Tidak terkait tugas)" : tugas.toString();
        }
    }

    private static class TransaksiTableModel extends AbstractTableModel {
        private final String[] columns = {"Tanggal", "Kategori", "Jenis", "Jumlah", "Tugas Terkait", "Catatan"};
        private List<Transaksi> rows = new ArrayList<>();

        public void setRows(List<Transaksi> rows) {
            this.rows = new ArrayList<>(rows);
            fireTableDataChanged();
        }

        public Transaksi getRowAt(int rowIndex) {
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
            if (columnIndex == 0) return LocalDate.class;
            if (columnIndex == 3) return Long.class;
            return String.class;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Transaksi tr = rows.get(rowIndex);
            switch (columnIndex) {
                case 0: return tr.getTanggal();
                case 1: return tr.getNamaKategori() != null ? tr.getNamaKategori() : "-";
                case 2: return tr.getJenisKategori() != null ? tr.getJenisKategori().getLabel() : "-";
                case 3: return tr.getJumlah();
                case 4: return tr.getJudulTugas() != null ? tr.getJudulTugas() : "-";
                case 5: return tr.getCatatan();
                default: return "";
            }
        }
    }
}