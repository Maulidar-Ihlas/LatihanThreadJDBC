package ui;

import data.MahasiswaDATA;
import model.Mahasiswa;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MahasiswaFrame extends JFrame {
    private final JTextField txtNim = new JTextField(15);
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtJurusan = new JTextField(18);
    private final JTextField txtIpk = new JTextField(8);
    private final JTextField txtCari = new JTextField(20);

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnMuatUlang = new JButton("Muat Ulang");
    private final JLabel lblStatus = new JLabel("Siap.");

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"ID", "NIM", "Nama Lengkap", "Jurusan", "IPK"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblMahasiswa = new JTable(tableModel);
    private final MahasiswaDATA dao = new MahasiswaDATA();

    private Integer selectedId = null;

    public MahasiswaFrame() {
        setTitle("Manajemen Data Mahasiswa - Thread, DAO & JDBC");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);
        initComponents();
        initListeners();
        loadDataAsync("");
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder("Form Data Mahasiswa"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("NIM:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        formPanel.add(txtNim, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Nama Lengkap:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        formPanel.add(txtNama, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Jurusan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        formPanel.add(txtJurusan, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("IPK (0.00 - 4.00):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        formPanel.add(txtIpk, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnUbah);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnReset);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        gbc.insets = new Insets(10, 4, 4, 4);
        formPanel.add(buttonPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchPanel.add(new JLabel("Cari (NIM / Nama):"));
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnMuatUlang);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        tblMahasiswa.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblMahasiswa.setRowHeight(24);
        centerPanel.add(new JScrollPane(tblMahasiswa), BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        lblStatus.setBorder(new EmptyBorder(4, 2, 0, 2));
        mainPanel.add(lblStatus, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void initListeners() {
        btnSimpan.addActionListener(e -> {
            if (!validateInput()) return;

            Mahasiswa m = new Mahasiswa(
                txtNim.getText().trim(),
                txtNama.getText().trim(),
                txtJurusan.getText().trim(),
                Double.parseDouble(txtIpk.getText().trim())
            );

            setBusyState(true, "Saving...");
            new Thread(() -> {
                try {
                    Thread.sleep(800); // Simulasi proses background
                    dao.insert(m);
                    List<Mahasiswa> list = dao.findAll(txtCari.getText().trim());

                    SwingUtilities.invokeLater(() -> {
                        refreshTable(list);
                        resetForm();
                        setBusyState(false, "Data mahasiswa berhasil disimpan.");
                    });
                } catch (SQLException | InterruptedException ex) {
                    SwingUtilities.invokeLater(() -> {
                        setBusyState(false, "Gagal menyimpan data.");
                        showSqlError("Gagal menyimpan data", ex);
                    });
                }
            }).start();
        });

        btnUbah.addActionListener(e -> {
            if (selectedId == null || !validateInput()) return;

            Mahasiswa m = new Mahasiswa(
                selectedId,
                txtNim.getText().trim(),
                txtNama.getText().trim(),
                txtJurusan.getText().trim(),
                Double.parseDouble(txtIpk.getText().trim())
            );

            setBusyState(true, "Updating...");
            new Thread(() -> {
                try {
                    dao.update(m);
                    List<Mahasiswa> list = dao.findAll(txtCari.getText().trim());

                    SwingUtilities.invokeLater(() -> {
                        refreshTable(list);
                        resetForm();
                        setBusyState(false, "Data mahasiswa berhasil diperbarui.");
                    });
                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() -> {
                        setBusyState(false, "Gagal memperbarui data.");
                        showSqlError("Gagal memperbarui data", ex);
                    });
                }
            }).start();
        });

        btnHapus.addActionListener(e -> {
            if (selectedId == null) return;

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus data \"" + txtNama.getText().trim() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) return;

            int idToDelete = selectedId;
            setBusyState(true, "Deleting...");
            new Thread(() -> {
                try {
                    dao.delete(idToDelete);
                    List<Mahasiswa> list = dao.findAll(txtCari.getText().trim());

                    SwingUtilities.invokeLater(() -> {
                        refreshTable(list);
                        resetForm();
                        setBusyState(false, "Data mahasiswa berhasil dihapus.");
                    });
                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() -> {
                        setBusyState(false, "Gagal menghapus data.");
                        showSqlError("Gagal menghapus data", ex);
                    });
                }
            }).start();
        });

        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> loadDataAsync(txtCari.getText().trim()));
        txtCari.addActionListener(e -> loadDataAsync(txtCari.getText().trim()));
        btnMuatUlang.addActionListener(e -> {
            txtCari.setText("");
            loadDataAsync("");
        });

        tblMahasiswa.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblMahasiswa.getSelectedRow() != -1) {
                int row = tblMahasiswa.getSelectedRow();
                selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                txtNim.setText(tableModel.getValueAt(row, 1).toString());
                txtNama.setText(tableModel.getValueAt(row, 2).toString());
                txtJurusan.setText(tableModel.getValueAt(row, 3).toString());
                txtIpk.setText(tableModel.getValueAt(row, 4).toString());

                btnSimpan.setEnabled(false);
                btnUbah.setEnabled(true);
                btnHapus.setEnabled(true);
            }
        });
    }

    private void loadDataAsync(String keyword) {
        setBusyState(true, "Memuat data...");
        new Thread(() -> {
            try {
                List<Mahasiswa> list = dao.findAll(keyword);
                SwingUtilities.invokeLater(() -> {
                    refreshTable(list);
                    setBusyState(false, "Menampilkan " + list.size() + " data mahasiswa.");
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusyState(false, "Gagal memuat data.");
                    showSqlError("Gagal memuat data dari database", ex);
                });
            }
        }).start();
    }

    private void setBusyState(boolean busy, String statusText) {
        lblStatus.setText(statusText);
        if (busy) {
            btnSimpan.setEnabled(false);
            btnUbah.setEnabled(false);
            btnHapus.setEnabled(false);
            btnCari.setEnabled(false);
            btnMuatUlang.setEnabled(false);
        } else {
            boolean hasSelection = selectedId != null;
            btnSimpan.setEnabled(!hasSelection);
            btnUbah.setEnabled(hasSelection);
            btnHapus.setEnabled(hasSelection);
            btnCari.setEnabled(true);
            btnMuatUlang.setEnabled(true);
        }
    }

    private void refreshTable(List<Mahasiswa> list) {
        tableModel.setRowCount(0);
        for (Mahasiswa m : list) {
            tableModel.addRow(new Object[]{
                m.getId(),
                m.getNim(),
                m.getNama(),
                m.getJurusan(),
                String.format("%.2f", m.getIpk())
            });
        }
    }

    private boolean validateInput() {
        String nim = txtNim.getText().trim();
        String nama = txtNama.getText().trim();
        String jurusan = txtJurusan.getText().trim();
        String ipkStr = txtIpk.getText().trim();

        if (nim.isEmpty() || nama.isEmpty() || jurusan.isEmpty() || ipkStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            double ipk = Double.parseDouble(ipkStr);
            if (ipk < 0.0 || ipk > 4.0) {
                JOptionPane.showMessageDialog(this, "IPK harus di antara 0.00 dan 4.00.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "IPK harus berupa angka desimal (contoh: 3.75).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void resetForm() {
        selectedId = null;
        txtNim.setText("");
        txtNama.setText("");
        txtJurusan.setText("");
        txtIpk.setText("");
        tblMahasiswa.clearSelection();

        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        txtNim.requestFocus();
    }

    private void showSqlError(String title, Exception ex) {
        JOptionPane.showMessageDialog(this, title + ":\n" + ex.getMessage(), "Kesalahan SQL", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MahasiswaFrame().setVisible(true));
    }
}