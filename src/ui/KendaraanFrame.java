package ui;

import data.KendaraanDAO;
import model.Kendaraan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class KendaraanFrame extends JFrame {

    private interface Tugas {
        void jalankan() throws Exception;
    }

    private final KendaraanDAO dao = new KendaraanDAO();

    private final JTextField txtPlat = new JTextField(15);
    private final JTextField txtMerk = new JTextField(25);
    private final JComboBox<String> cmbJenis =
            new JComboBox<>(new String[]{"Mobil", "Motor", "Bus", "Truk"});
    private final JTextField txtTarif = new JTextField(12);
    private final JTextField txtCari = new JTextField(20);

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnMuat = new JButton("Muat Ulang");

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"ID", "Plat Nomor", "Merk", "Jenis", "Tarif / Hari"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final JLabel lblStatus = new JLabel("Siap.");

    private int idTerpilih = -1;

    public KendaraanFrame() {
        super("Aplikasi Rental Kendaraan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(840, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(buatPanelForm(), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariTabel();
        });

        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        txtCari.addActionListener(e -> muatData(txtCari.getText()));
        btnMuat.addActionListener(e -> {
            txtCari.setText("");
            muatData(null);
        });

        muatData(null);
    }

    private JPanel buatPanelForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;

        tambahBaris(form, g, 0, "Plat Nomor", txtPlat);
        tambahBaris(form, g, 1, "Merk / Tipe", txtMerk);
        tambahBaris(form, g, 2, "Jenis", cmbJenis);
        tambahBaris(form, g, 3, "Tarif per Hari (Rp)", txtTarif);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2;
        form.add(tombol, g);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari (Plat / Merk):"));
        cari.add(txtCari);
        cari.add(btnCari);
        cari.add(btnMuat);
        g.gridy = 5;
        form.add(cari, g);

        return form;
    }

    private void tambahBaris(JPanel p, GridBagConstraints g, int baris, String label, JComponent komponen) {
        g.gridx = 0; g.gridy = baris; g.gridwidth = 1;
        p.add(new JLabel(label), g);
        g.gridx = 1;
        p.add(komponen, g);
    }

    private void aksiSimpan() {
        Kendaraan k = bacaForm(false);
        if (k == null) return;
        kerjakan("Menyimpan data...", () -> {
            Thread.sleep(800);
            dao.tambah(k);
        }, () -> {
            resetForm();
            muatData(null);
            lblStatus.setText("Data berhasil disimpan.");
        });
    }

    private void aksiUbah() {
        if (idTerpilih < 0) {
            peringatan("Pilih data pada tabel terlebih dahulu.");
            return;
        }
        Kendaraan k = bacaForm(true);
        if (k == null) return;
        kerjakan("Mengubah data...", () -> dao.ubah(k), () -> {
            resetForm();
            muatData(null);
            lblStatus.setText("Data berhasil diubah.");
        });
    }

    private void aksiHapus() {
        if (idTerpilih < 0) {
            peringatan("Pilih data pada tabel terlebih dahulu.");
            return;
        }
        int ya = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (ya != JOptionPane.YES_OPTION) return;

        final int id = idTerpilih;
        kerjakan("Menghapus data...", () -> dao.hapus(id), () -> {
            resetForm();
            muatData(null);
            lblStatus.setText("Data berhasil dihapus.");
        });
    }

    private void kerjakan(String pesan, Tugas tugas, Runnable setelahSukses) {
        aturSibuk(true, pesan);
        Thread t = new Thread(() -> {
            try {
                tugas.jalankan();
                SwingUtilities.invokeLater(() -> {
                    aturSibuk(false, "Selesai.");
                    setelahSukses.run();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    aturSibuk(false, "Gagal.");
                    JOptionPane.showMessageDialog(this,
                            "Terjadi kesalahan:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        });
        t.start();
    }

    private void muatData(String kataKunci) {
        aturSibuk(true, "Memuat data...");
        new Thread(() -> {
            try {
                List<Kendaraan> daftar = dao.cari(kataKunci);
                SwingUtilities.invokeLater(() -> {
                    modelTabel.setRowCount(0);
                    for (Kendaraan k : daftar) {
                        modelTabel.addRow(new Object[]{
                                k.getId(), k.getPlatNomor(), k.getMerk(),
                                k.getJenis(), k.getTarifPerHari()});
                    }
                    aturSibuk(false, "Menampilkan " + daftar.size() + " data.");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    aturSibuk(false, "Gagal memuat data.");
                    JOptionPane.showMessageDialog(this,
                            "Gagal terhubung ke database:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void aturSibuk(boolean sibuk, String status) {
        btnSimpan.setEnabled(!sibuk);
        btnUbah.setEnabled(!sibuk);
        btnHapus.setEnabled(!sibuk);
        btnReset.setEnabled(!sibuk);
        btnCari.setEnabled(!sibuk);
        btnMuat.setEnabled(!sibuk);
        lblStatus.setText(status);
    }

    private Kendaraan bacaForm(boolean denganId) {
        String plat = txtPlat.getText().trim();
        String merk = txtMerk.getText().trim();
        String jenis = (String) cmbJenis.getSelectedItem();
        String tarifTeks = txtTarif.getText().trim();

        if (plat.isEmpty() || merk.isEmpty() || tarifTeks.isEmpty()) {
            peringatan("Semua field wajib diisi.");
            return null;
        }
        double tarif;
        try {
            tarif = Double.parseDouble(tarifTeks);
        } catch (NumberFormatException e) {
            peringatan("Tarif harus berupa angka (contoh: 350000).");
            return null;
        }
        if (tarif <= 0) {
            peringatan("Tarif harus lebih besar dari 0.");
            return null;
        }
        return new Kendaraan(denganId ? idTerpilih : 0, plat.toUpperCase(), merk, jenis, tarif);
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) return;
        idTerpilih = (int) modelTabel.getValueAt(baris, 0);
        txtPlat.setText(String.valueOf(modelTabel.getValueAt(baris, 1)));
        txtMerk.setText(String.valueOf(modelTabel.getValueAt(baris, 2)));
        cmbJenis.setSelectedItem(String.valueOf(modelTabel.getValueAt(baris, 3)));
        txtTarif.setText(String.valueOf(modelTabel.getValueAt(baris, 4)));
    }

    private void resetForm() {
        idTerpilih = -1;
        txtPlat.setText("");
        txtMerk.setText("");
        cmbJenis.setSelectedIndex(0);
        txtTarif.setText("");
        tabel.clearSelection();
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KendaraanFrame().setVisible(true));
    }
}
