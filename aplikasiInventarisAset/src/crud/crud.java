/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package crud;

import com.itextpdf.text.Document;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Kategori;
import model.Aset;

/**
 *
 * @author User
 */
public class crud {
    
    public Connection conn;
    NumberFormat kursIDR = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public crud() {
        koneksi myKoneksi = new koneksi();
        conn = myKoneksi.getKoneksi();
    }

    public String formatRupiah(double val) {
        return kursIDR.format(val);
    }

    // ==========================================
    // MANAJEMEN KATEGORI
    // ==========================================

    public void tampilKategori(DefaultTableModel model, String keyword) {
        model.setRowCount(0);
        String sql = "SELECT * FROM kategori WHERE nama_kategori LIKE ? ORDER BY id_kategori ASC";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_kategori"),
                    rs.getString("nama_kategori"),
                    rs.getString("kode_rak")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error Kategori: " + e.getMessage());
        }
    }

    public boolean simpanKategori(Kategori k) {
        String sql = "INSERT INTO kategori (nama_kategori, kode_rak) VALUES (?,?)";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, k.getNama());
            ps.setString(2, k.getKodeRak());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean ubahKategori(Kategori k) {
        String sql = "UPDATE kategori SET nama_kategori=?, kode_rak=? WHERE id_kategori=?";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, k.getNama());
            ps.setString(2, k.getKodeRak());
            ps.setInt(3, k.getId());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hapusKategori(int id) {
        try {
            String sql = "DELETE FROM kategori WHERE id_kategori=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal Hapus (Kategori dipakai di Aset?)");
            return false;
        }
    }

    // ==========================================
    // MANAJEMEN ASET
    // ==========================================

    public void tampilAset(DefaultTableModel model, String keyword) {
        model.setRowCount(0);
        String sql = "SELECT a.id_aset, k.nama_kategori, a.nama_aset, a.merk, a.tgl_beli, a.harga, a.kondisi " +
                     "FROM aset a JOIN kategori k ON a.id_kategori = k.id_kategori " +
                     "WHERE a.nama_aset LIKE ? OR a.merk LIKE ? ORDER BY a.id_aset DESC";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_aset"),
                    rs.getString("nama_kategori"),
                    rs.getString("nama_aset"),
                    rs.getString("merk"),
                    rs.getString("tgl_beli"),
                    formatRupiah(rs.getDouble("harga")),
                    rs.getString("kondisi")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean simpanAset(Aset a) {
        String sql = "INSERT INTO aset (id_kategori, nama_aset, merk, tgl_beli, harga, kondisi) VALUES (?,?,?,?,?,?)";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, a.getIdKategori());
            ps.setString(2, a.getNamaAset());
            ps.setString(3, a.getMerk());
            ps.setString(4, a.getTglBeli());
            ps.setDouble(5, a.getHarga());
            ps.setString(6, a.getKondisi());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean ubahAset(Aset a) {
        String sql = "UPDATE aset SET id_kategori=?, nama_aset=?, merk=?, tgl_beli=?, harga=?, kondisi=? WHERE id_aset=?";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, a.getIdKategori());
            ps.setString(2, a.getNamaAset());
            ps.setString(3, a.getMerk());
            ps.setString(4, a.getTglBeli());
            ps.setDouble(5, a.getHarga());
            ps.setString(6, a.getKondisi());
            ps.setInt(7, a.getId());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hapusAset(int id) {
        try {
            String sql = "DELETE FROM aset WHERE id_aset=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ==========================================
    // HELPER
    // ==========================================

    public void populateComboKategori(javax.swing.JComboBox cmb) {
        cmb.removeAllItems();
        try {
            String sql = "SELECT id_kategori, nama_kategori FROM kategori ORDER BY nama_kategori ASC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                cmb.addItem(rs.getInt("id_kategori") + " - " + rs.getString("nama_kategori"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void exportLaporanPdf(DefaultTableModel model, File file, String titleStr) {
        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();

            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph(titleStr, fontTitle);
            title.setAlignment(Paragraph.ALIGN_CENTER);
            doc.add(title);
            doc.add(new Paragraph(" ")); 

            PdfPTable table = new PdfPTable(model.getColumnCount());
            table.setWidthPercentage(100);

            for(int i=0; i<model.getColumnCount(); i++) {
                table.addCell(model.getColumnName(i));
            }

            for (int i = 0; i < model.getRowCount(); i++) {
                for(int j=0; j<model.getColumnCount(); j++) {
                    table.addCell(model.getValueAt(i, j).toString());
                }
            }

            doc.add(table);
            doc.close();
            JOptionPane.showMessageDialog(null, "Export PDF Sukses!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal Export: " + e.getMessage());
        }
    }
}