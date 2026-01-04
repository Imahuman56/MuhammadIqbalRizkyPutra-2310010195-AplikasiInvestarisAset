/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author User
 */
public class Kategori {
    private int id;
    private String nama;
    private String kodeRak;

    public Kategori() {}

    public Kategori(int id, String nama, String kodeRak) {
        this.id = id;
        this.nama = nama;
        this.kodeRak = kodeRak;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getKodeRak() { return kodeRak; }
    public void setKodeRak(String kodeRak) { this.kodeRak = kodeRak; }
}