/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author User
 */
public class Aset {
    private int id;
    private int idKategori;
    private String namaAset;
    private String merk;
    private String tglBeli;
    private double harga;
    private String kondisi;

    public Aset() {}

    public Aset(int id, int idKategori, String namaAset, String merk, String tglBeli, double harga, String kondisi) {
        this.id = id;
        this.idKategori = idKategori;
        this.namaAset = namaAset;
        this.merk = merk;
        this.tglBeli = tglBeli;
        this.harga = harga;
        this.kondisi = kondisi;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }
    public String getNamaAset() { return namaAset; }
    public void setNamaAset(String namaAset) { this.namaAset = namaAset; }
    public String getMerk() { return merk; }
    public void setMerk(String merk) { this.merk = merk; }
    public String getTglBeli() { return tglBeli; }
    public void setTglBeli(String tglBeli) { this.tglBeli = tglBeli; }
    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }
    public String getKondisi() { return kondisi; }
    public void setKondisi(String kondisi) { this.kondisi = kondisi; }
}