/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package form;

import com.toedter.calendar.JDateChooser;
import crud.crud;
import model.Kategori;
import model.Aset;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.*;
import java.io.File;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 *
 * @author User
 */
public class FrameAsset extends javax.swing.JFrame {

    crud myCrud;
    DefaultTableModel modelKat;
    DefaultTableModel modelAset;
    
    // Warna Tema
    Color primaryColor = new Color(0, 102, 102); 
    Color textWhite = Color.WHITE;
    
    NumberFormat kursIDR = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public FrameAsset() {
        initComponents();
        getContentPane().setBackground(new Color(238, 238, 238));
        initCustomLogic();
        initIcons(); // Setup Tampilan Emoji
    }

    // --- IMPLEMENTASI EMOJI TANPA GAMBAR ---
    private void initIcons() {
        // 1. Tab Navigasi (JTabbedPane)
        tabMain.setTitleAt(0, "📂 Master Kategori");
        tabMain.setTitleAt(1, "📦 Data Aset");
        tabMain.setTitleAt(2, "📊 Laporan");

        // 2. Tombol CRUD Kategori
        // Cek kondisi teks saat ini agar tidak tertimpa jika sedang mode edit
        if (txtIdKat.getText().isEmpty()) {
            btnSimpanKat.setText("💾 Simpan");
        }
        btnHapusKat.setText("🗑️ Hapus");
        btnResetKat.setText("🔄 Reset");

        // 3. Tombol CRUD Aset
        if (txtNamaAset.getText().isEmpty()) {
            btnSimpanAset.setText("💾 Simpan");
        }
        btnHapusAset.setText("🗑️ Hapus");
        btnResetAset.setText("🔄 Reset");

        // 4. Tombol Laporan
        btnCetakKat.setText("🖨️ Laporan Kategori (PDF)");
        btnCetakAset.setText("🖨️ Laporan Aset (PDF)");

        // 5. Judul Border Pencarian
        // Menggunakan BorderFactory untuk mengganti judul border yang sudah ada di XML
        txtCariKat.setBorder(javax.swing.BorderFactory.createTitledBorder(
                javax.swing.BorderFactory.createLineBorder(primaryColor), "🔍 Cari Kategori..."));
        
        txtCariAset.setBorder(javax.swing.BorderFactory.createTitledBorder(
                javax.swing.BorderFactory.createLineBorder(primaryColor), "🔍 Cari Aset (Nama/Merk)..."));
    }

    private void initCustomLogic() {
        myCrud = new crud();
        
        if (myCrud.conn == null) {
            JOptionPane.showMessageDialog(this, "Koneksi Database Gagal!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }

        setupTableKategori();
        setupTableAset();
        styleTable(tblKat);
        styleTable(tblAset);
        
        refreshKategori();
        refreshAset();
        
        if(dtBeli.getDate() == null) dtBeli.setDate(new Date());
        
        setupCurrencyField(txtHarga);
        myCrud.populateComboKategori(cmbKategori);
        
        tabMain.addChangeListener((e) -> {
            int index = tabMain.getSelectedIndex();
            if (index == 1) { 
                myCrud.populateComboKategori(cmbKategori);
                refreshAset(); 
            }
        });
    }

    private void styleTable(JTable table) {
        JTableHeader header = table.getTableHeader();
        header.setBackground(primaryColor);
        header.setForeground(textWhite);
        header.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        header.setOpaque(false);
        
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(new Color(255, 204, 102));
        table.setSelectionForeground(Color.BLACK);
    }

    private void setupCurrencyField(JTextField txt) {
        txt.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar())) e.consume();
            }
        });
        txt.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                String clean = txt.getText().replaceAll("[^0-9]", "");
                txt.setText(clean);
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (!txt.getText().isEmpty()) {
                    try {
                        double val = Double.parseDouble(txt.getText());
                        txt.setText(kursIDR.format(val));
                    } catch (Exception ex) {}
                }
            }
        });
    }
    
    private double parseRupiah(String text) {
        try {
            return Double.parseDouble(text.replaceAll("[^0-9]", ""));
        } catch (Exception e) { return 0; }
    }

    private void setupTableKategori() {
        String[] header = {"ID", "Nama Kategori", "Lokasi Rak"};
        modelKat = new DefaultTableModel(header, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblKat.setModel(modelKat);
    }

    private void setupTableAset() {
        String[] header = {"ID", "Kategori", "Nama Aset", "Merk", "Tgl Beli", "Harga", "Kondisi"};
        modelAset = new DefaultTableModel(header, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAset.setModel(modelAset);
    }

    private void refreshKategori() {
        myCrud.tampilKategori(modelKat, "");
    }

    private void resetKategori() {
        txtIdKat.setText("");
        txtNamaKat.setText("");
        txtRak.setText("");
        
        btnSimpanKat.setText("💾 Simpan"); // Reset text tombol
        tblKat.clearSelection();
        refreshKategori();
    }

    private void refreshAset() {
        myCrud.tampilAset(modelAset, "");
    }

    private void resetAset() {
        cmbKategori.setSelectedIndex(-1);
        if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
        txtNamaAset.setText("");
        txtMerk.setText("");
        dtBeli.setDate(new Date());
        txtHarga.setText("");
        cmbKondisi.setSelectedIndex(0);
        
        btnSimpanAset.setText("💾 Simpan"); // Reset text tombol
        tblAset.clearSelection();
        refreshAset();
    }

    private void exportPdf(DefaultTableModel model, String filename, String title) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(filename));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new File(file.getParentFile(), file.getName() + ".pdf");
            }
            myCrud.exportLaporanPdf(model, file, title);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        tabMain = new javax.swing.JTabbedPane();
        tabKategori = new javax.swing.JPanel();
        pnlFormKat = new javax.swing.JPanel();
        lblIdKat = new javax.swing.JLabel();
        txtIdKat = new javax.swing.JTextField();
        lblNamaKat = new javax.swing.JLabel();
        txtNamaKat = new javax.swing.JTextField();
        lblRak = new javax.swing.JLabel();
        txtRak = new javax.swing.JTextField();
        pnlBtnKat = new javax.swing.JPanel();
        btnSimpanKat = new javax.swing.JButton();
        btnHapusKat = new javax.swing.JButton();
        btnResetKat = new javax.swing.JButton();
        pnlTableKat = new javax.swing.JPanel();
        txtCariKat = new javax.swing.JTextField();
        scrollKat = new javax.swing.JScrollPane();
        tblKat = new javax.swing.JTable();
        tabAset = new javax.swing.JPanel();
        pnlFormAset = new javax.swing.JPanel();
        lblKategori = new javax.swing.JLabel();
        cmbKategori = new javax.swing.JComboBox<>();
        lblNamaAset = new javax.swing.JLabel();
        txtNamaAset = new javax.swing.JTextField();
        lblMerk = new javax.swing.JLabel();
        txtMerk = new javax.swing.JTextField();
        lblTgl = new javax.swing.JLabel();
        dtBeli = new com.toedter.calendar.JDateChooser();
        lblHarga = new javax.swing.JLabel();
        txtHarga = new javax.swing.JTextField();
        lblKondisi = new javax.swing.JLabel();
        cmbKondisi = new javax.swing.JComboBox<>();
        pnlBtnAset = new javax.swing.JPanel();
        btnSimpanAset = new javax.swing.JButton();
        btnHapusAset = new javax.swing.JButton();
        btnResetAset = new javax.swing.JButton();
        pnlTableAset = new javax.swing.JPanel();
        txtCariAset = new javax.swing.JTextField();
        scrollAset = new javax.swing.JScrollPane();
        tblAset = new javax.swing.JTable();
        tabLaporan = new javax.swing.JPanel();
        btnCetakKat = new javax.swing.JButton();
        btnCetakAset = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("INVENTARIS ASET KANTOR");
        setBackground(new java.awt.Color(238, 238, 238));

        tabMain.setBackground(new java.awt.Color(255, 255, 255));
        tabMain.setFont(new java.awt.Font("Segoe UI Emoji", 1, 14)); 

        tabKategori.setBackground(new java.awt.Color(250, 250, 250));
        tabKategori.setLayout(new java.awt.BorderLayout(10, 0));

        pnlFormKat.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormKat.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Kelola Kategori", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Emoji", 1, 12), new java.awt.Color(0, 102, 102))); 
        pnlFormKat.setPreferredSize(new java.awt.Dimension(300, 0));
        pnlFormKat.setLayout(new java.awt.GridLayout(0, 1, 0, 10));

        lblIdKat.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        lblIdKat.setText("ID Kategori");
        pnlFormKat.add(lblIdKat);

        txtIdKat.setEditable(false);
        txtIdKat.setBackground(new java.awt.Color(240, 240, 240));
        txtIdKat.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        pnlFormKat.add(txtIdKat);

        lblNamaKat.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        lblNamaKat.setText("Nama Kategori");
        pnlFormKat.add(lblNamaKat);

        txtNamaKat.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        pnlFormKat.add(txtNamaKat);

        lblRak.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        lblRak.setText("Kode Rak Penyimpanan");
        pnlFormKat.add(lblRak);

        txtRak.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        pnlFormKat.add(txtRak);

        pnlBtnKat.setOpaque(false);
        pnlBtnKat.setLayout(new java.awt.GridLayout(1, 0, 5, 0));

        btnSimpanKat.setBackground(new java.awt.Color(0, 102, 102));
        btnSimpanKat.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); 
        btnSimpanKat.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanKat.setText("Simpan");
        btnSimpanKat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanKatActionPerformed(evt);
            }
        });
        pnlBtnKat.add(btnSimpanKat);

        btnHapusKat.setBackground(new java.awt.Color(204, 0, 0));
        btnHapusKat.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); 
        btnHapusKat.setForeground(new java.awt.Color(255, 255, 255));
        btnHapusKat.setText("Hapus");
        btnHapusKat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusKatActionPerformed(evt);
            }
        });
        pnlBtnKat.add(btnHapusKat);

        btnResetKat.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); 
        btnResetKat.setText("Reset");
        btnResetKat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetKatActionPerformed(evt);
            }
        });
        pnlBtnKat.add(btnResetKat);

        pnlFormKat.add(pnlBtnKat);

        tabKategori.add(pnlFormKat, java.awt.BorderLayout.WEST);

        pnlTableKat.setOpaque(false);
        pnlTableKat.setLayout(new java.awt.BorderLayout());

        txtCariKat.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        txtCariKat.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Cari Kategori...", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Emoji", 1, 12), new java.awt.Color(0, 102, 102))); 
        txtCariKat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariKatKeyReleased(evt);
            }
        });
        pnlTableKat.add(txtCariKat, java.awt.BorderLayout.NORTH);

        scrollKat.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));

        tblKat.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        tblKat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tblKat.setRowHeight(25);
        tblKat.setSelectionBackground(new java.awt.Color(0, 102, 102));
        tblKat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblKatMouseClicked(evt);
            }
        });
        scrollKat.setViewportView(tblKat);

        pnlTableKat.add(scrollKat, java.awt.BorderLayout.CENTER);

        tabKategori.add(pnlTableKat, java.awt.BorderLayout.CENTER);

        tabMain.addTab("Master Kategori", tabKategori);

        tabAset.setBackground(new java.awt.Color(250, 250, 250));
        tabAset.setLayout(new java.awt.BorderLayout());

        pnlFormAset.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormAset.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Input Data Aset", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Emoji", 1, 12), new java.awt.Color(0, 102, 102))); 
        pnlFormAset.setPreferredSize(new java.awt.Dimension(350, 0));
        pnlFormAset.setLayout(new java.awt.GridLayout(0, 1, 0, 8));

        lblKategori.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        lblKategori.setText("Kategori");
        pnlFormAset.add(lblKategori);

        cmbKategori.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        pnlFormAset.add(cmbKategori);

        lblNamaAset.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        lblNamaAset.setText("Nama Aset");
        pnlFormAset.add(lblNamaAset);

        txtNamaAset.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        pnlFormAset.add(txtNamaAset);

        lblMerk.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        lblMerk.setText("Merk / Type");
        pnlFormAset.add(lblMerk);

        txtMerk.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        pnlFormAset.add(txtMerk);

        lblTgl.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        lblTgl.setText("Tanggal Beli");
        pnlFormAset.add(lblTgl);

        dtBeli.setDateFormatString("yyyy-MM-dd");
        dtBeli.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        pnlFormAset.add(dtBeli);

        lblHarga.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        lblHarga.setText("Harga Perolehan (Rp)");
        pnlFormAset.add(lblHarga);

        txtHarga.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        pnlFormAset.add(txtHarga);

        lblKondisi.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        lblKondisi.setText("Kondisi Aset");
        pnlFormAset.add(lblKondisi);

        cmbKondisi.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        cmbKondisi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Baik", "Rusak Ringan", "Rusak Berat" }));
        pnlFormAset.add(cmbKondisi);

        pnlBtnAset.setOpaque(false);
        pnlBtnAset.setLayout(new java.awt.GridLayout(1, 0, 5, 0));

        btnSimpanAset.setBackground(new java.awt.Color(0, 102, 102));
        btnSimpanAset.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); 
        btnSimpanAset.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanAset.setText("Simpan");
        btnSimpanAset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanAsetActionPerformed(evt);
            }
        });
        pnlBtnAset.add(btnSimpanAset);

        btnHapusAset.setBackground(new java.awt.Color(204, 0, 0));
        btnHapusAset.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); 
        btnHapusAset.setForeground(new java.awt.Color(255, 255, 255));
        btnHapusAset.setText("Hapus");
        btnHapusAset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusAsetActionPerformed(evt);
            }
        });
        pnlBtnAset.add(btnHapusAset);

        btnResetAset.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); 
        btnResetAset.setText("Reset");
        btnResetAset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetAsetActionPerformed(evt);
            }
        });
        pnlBtnAset.add(btnResetAset);

        pnlFormAset.add(pnlBtnAset);

        tabAset.add(pnlFormAset, java.awt.BorderLayout.WEST);

        pnlTableAset.setOpaque(false);
        pnlTableAset.setLayout(new java.awt.BorderLayout());

        txtCariAset.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        txtCariAset.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Cari Aset (Nama/Merk)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Emoji", 1, 12), new java.awt.Color(0, 102, 102))); 
        txtCariAset.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariAsetKeyReleased(evt);
            }
        });
        pnlTableAset.add(txtCariAset, java.awt.BorderLayout.NORTH);

        scrollAset.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));

        tblAset.setFont(new java.awt.Font("Segoe UI Emoji", 0, 12)); 
        tblAset.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tblAset.setRowHeight(25);
        tblAset.setSelectionBackground(new java.awt.Color(0, 102, 102));
        tblAset.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblAsetMouseClicked(evt);
            }
        });
        scrollAset.setViewportView(tblAset);

        pnlTableAset.add(scrollAset, java.awt.BorderLayout.CENTER);

        tabAset.add(pnlTableAset, java.awt.BorderLayout.CENTER);

        tabMain.addTab("Data Aset", tabAset);

        tabLaporan.setBackground(new java.awt.Color(250, 250, 250));
        tabLaporan.setLayout(new java.awt.GridBagLayout());

        btnCetakKat.setBackground(new java.awt.Color(0, 102, 102));
        btnCetakKat.setFont(new java.awt.Font("Segoe UI Emoji", 1, 14)); 
        btnCetakKat.setForeground(new java.awt.Color(255, 255, 255));
        btnCetakKat.setText("Laporan Data Kategori (PDF)");
        btnCetakKat.setPreferredSize(new java.awt.Dimension(300, 50));
        btnCetakKat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakKatActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.insets = new java.awt.Insets(10, 0, 10, 0);
        tabLaporan.add(btnCetakKat, gridBagConstraints);

        btnCetakAset.setBackground(new java.awt.Color(0, 51, 51));
        btnCetakAset.setFont(new java.awt.Font("Segoe UI Emoji", 1, 14)); 
        btnCetakAset.setForeground(new java.awt.Color(255, 255, 255));
        btnCetakAset.setText("Laporan Inventaris Aset (PDF)");
        btnCetakAset.setPreferredSize(new java.awt.Dimension(300, 50));
        btnCetakAset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakAsetActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(10, 0, 10, 0);
        tabLaporan.add(btnCetakAset, gridBagConstraints);

        tabMain.addTab("Laporan", tabLaporan);

        getContentPane().add(tabMain, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanKatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-HEADEREND:event_btnSimpanKatActionPerformed
        String nama = txtNamaKat.getText();
        String rak = txtRak.getText();

        if (nama.isEmpty() || rak.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi Data Kategori!");
            return;
        }

        Kategori k = new Kategori(0, nama, rak);

        if (btnSimpanKat.getText().contains("Simpan")) {
            if (myCrud.simpanKategori(k)) {
                JOptionPane.showMessageDialog(this, "Kategori Disimpan");
                resetKategori();
            }
        } else {
            k.setId(Integer.parseInt(txtIdKat.getText()));
            if (myCrud.ubahKategori(k)) {
                JOptionPane.showMessageDialog(this, "Kategori Diubah");
                resetKategori();
            }
        }
    }//GEN-LAST:event_btnSimpanKatActionPerformed

    private void btnHapusKatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-HEADEREND:event_btnHapusKatActionPerformed
        if (!txtIdKat.getText().isEmpty()) {
            if (JOptionPane.showConfirmDialog(this, "Hapus Kategori ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                myCrud.hapusKategori(Integer.parseInt(txtIdKat.getText()));
                resetKategori();
            }
        }
    }//GEN-LAST:event_btnHapusKatActionPerformed

    private void btnResetKatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-HEADEREND:event_btnResetKatActionPerformed
        resetKategori();
    }//GEN-LAST:event_btnResetKatActionPerformed

    private void txtCariKatKeyReleased(java.awt.event.KeyEvent evt) {//GEN-HEADEREND:event_txtCariKatKeyReleased
        myCrud.tampilKategori(modelKat, txtCariKat.getText());
    }//GEN-LAST:event_txtCariKatKeyReleased

    private void tblKatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-HEADEREND:event_tblKatMouseClicked
        int row = tblKat.getSelectedRow();
        if (row != -1) {
            txtIdKat.setText(tblKat.getValueAt(row, 0).toString());
            txtNamaKat.setText(tblKat.getValueAt(row, 1).toString());
            txtRak.setText(tblKat.getValueAt(row, 2).toString());
            
            btnSimpanKat.setText("✏️ Ubah");
        }
    }//GEN-LAST:event_tblKatMouseClicked

    private void btnSimpanAsetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-HEADEREND:event_btnSimpanAsetActionPerformed
        if (cmbKategori.getSelectedItem() == null || txtNamaAset.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi Data Aset!");
            return;
        }

        try {
            String catStr = cmbKategori.getSelectedItem().toString();
            int idKat = Integer.parseInt(catStr.split(" - ")[0]);
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String tgl = sdf.format(dtBeli.getDate());
            double harga = parseRupiah(txtHarga.getText());
            
            Aset a = new Aset();
            a.setIdKategori(idKat);
            a.setNamaAset(txtNamaAset.getText());
            a.setMerk(txtMerk.getText());
            a.setTglBeli(tgl);
            a.setHarga(harga);
            a.setKondisi(cmbKondisi.getSelectedItem().toString());

            if (btnSimpanAset.getText().contains("Simpan")) {
                if (myCrud.simpanAset(a)) {
                    JOptionPane.showMessageDialog(this, "Aset Berhasil Disimpan!");
                    resetAset();
                }
            } else {
                int row = tblAset.getSelectedRow();
                int idAset = Integer.parseInt(tblAset.getValueAt(row, 0).toString());
                a.setId(idAset);
                if (myCrud.ubahAset(a)) {
                    JOptionPane.showMessageDialog(this, "Data Aset Diubah!");
                    resetAset();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error input: " + e.getMessage());
        }
    }//GEN-LAST:event_btnSimpanAsetActionPerformed

    private void btnHapusAsetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-HEADEREND:event_btnHapusAsetActionPerformed
        int row = tblAset.getSelectedRow();
        if (row != -1) {
            int id = Integer.parseInt(tblAset.getValueAt(row, 0).toString());
            if (JOptionPane.showConfirmDialog(this, "Hapus Data Aset?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                myCrud.hapusAset(id);
                resetAset();
            }
        }
    }//GEN-LAST:event_btnHapusAsetActionPerformed

    private void btnResetAsetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-HEADEREND:event_btnResetAsetActionPerformed
        resetAset();
    }//GEN-LAST:event_btnResetAsetActionPerformed

    private void txtCariAsetKeyReleased(java.awt.event.KeyEvent evt) {//GEN-HEADEREND:event_txtCariAsetKeyReleased
        myCrud.tampilAset(modelAset, txtCariAset.getText());
    }//GEN-LAST:event_txtCariAsetKeyReleased

    private void tblAsetMouseClicked(java.awt.event.MouseEvent evt) {//GEN-HEADEREND:event_tblAsetMouseClicked
        int row = tblAset.getSelectedRow();
        if (row != -1) {
            String catName = tblAset.getValueAt(row, 1).toString();
            for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                if (cmbKategori.getItemAt(i).contains(catName)) {
                    cmbKategori.setSelectedIndex(i);
                    break;
                }
            }
            txtNamaAset.setText(tblAset.getValueAt(row, 2).toString());
            txtMerk.setText(tblAset.getValueAt(row, 3).toString());
            try {
                Date tgl = new SimpleDateFormat("yyyy-MM-dd").parse(tblAset.getValueAt(row, 4).toString());
                dtBeli.setDate(tgl);
            } catch (Exception e) {}
            
            String hargaStr = tblAset.getValueAt(row, 5).toString();
            txtHarga.setText(hargaStr);
            
            cmbKondisi.setSelectedItem(tblAset.getValueAt(row, 6).toString());
            
            btnSimpanAset.setText("✏️ Ubah");
        }
    }//GEN-LAST:event_tblAsetMouseClicked

    private void btnCetakKatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-HEADEREND:event_btnCetakKatActionPerformed
        exportPdf(modelKat, "Laporan_Kategori.pdf", "Data Kategori Aset");
    }//GEN-LAST:event_btnCetakKatActionPerformed

    private void btnCetakAsetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-HEADEREND:event_btnCetakAsetActionPerformed
        exportPdf(modelAset, "Laporan_Aset.pdf", "Laporan Inventaris Aset");
    }//GEN-LAST:event_btnCetakAsetActionPerformed

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {}
        java.awt.EventQueue.invokeLater(() -> new FrameAsset().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCetakAset;
    private javax.swing.JButton btnCetakKat;
    private javax.swing.JButton btnHapusAset;
    private javax.swing.JButton btnHapusKat;
    private javax.swing.JButton btnResetAset;
    private javax.swing.JButton btnResetKat;
    private javax.swing.JButton btnSimpanAset;
    private javax.swing.JButton btnSimpanKat;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JComboBox<String> cmbKondisi;
    private com.toedter.calendar.JDateChooser dtBeli;
    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblIdKat;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblKondisi;
    private javax.swing.JLabel lblMerk;
    private javax.swing.JLabel lblNamaAset;
    private javax.swing.JLabel lblNamaKat;
    private javax.swing.JLabel lblRak;
    private javax.swing.JLabel lblTgl;
    private javax.swing.JPanel pnlBtnAset;
    private javax.swing.JPanel pnlBtnKat;
    private javax.swing.JPanel pnlFormAset;
    private javax.swing.JPanel pnlFormKat;
    private javax.swing.JPanel pnlTableAset;
    private javax.swing.JPanel pnlTableKat;
    private javax.swing.JScrollPane scrollAset;
    private javax.swing.JScrollPane scrollKat;
    private javax.swing.JPanel tabAset;
    private javax.swing.JPanel tabKategori;
    private javax.swing.JPanel tabLaporan;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblAset;
    private javax.swing.JTable tblKat;
    private javax.swing.JTextField txtCariAset;
    private javax.swing.JTextField txtCariKat;
    private javax.swing.JTextField txtHarga;
    private javax.swing.JTextField txtIdKat;
    private javax.swing.JTextField txtMerk;
    private javax.swing.JTextField txtNamaAset;
    private javax.swing.JTextField txtNamaKat;
    private javax.swing.JTextField txtRak;
    // End of variables declaration//GEN-END:variables
}