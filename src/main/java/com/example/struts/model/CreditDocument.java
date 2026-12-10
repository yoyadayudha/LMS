package com.example.struts.model;

import java.io.Serializable;

public class CreditDocument {
    private static final long serialVersionUID = 1L;

    private  Long id;
    private String noReferensi;
    private String kodeDokumen;
    private String namaDokumen;
    private String kategoriDokumen;
    private String noDokumen;
    private String tglDokumen;
    private String keterangan;

    public CreditDocument() {
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getNoReferensi() {
        return noReferensi;
    }
    public void setNoReferensi(String noReferensi) {
        this.noReferensi = noReferensi;
    }
    public String getKodeDokumen() {
        return kodeDokumen;
    }
    public void setKodeDokumen(String kodeDokumen) {
        this.kodeDokumen = kodeDokumen;
    }
    public String getNamaDokumen() {
        return namaDokumen;
    }
    public void setNamaDokumen(String namaDokumen) {
        this.namaDokumen = namaDokumen;
    }
    public String getKategoriDokumen() {
        return kategoriDokumen;
    }
    public void setKategoriDokumen(String kategoriDokumen) {
        this.kategoriDokumen = kategoriDokumen;
    }
    public String getNoDokumen() {
        return noDokumen;
    }
    public void setNoDokumen(String noDokumen) {
        this.noDokumen = noDokumen;
    }
    public String getTglDokumen() {
        return tglDokumen;
    }
    public void setTglDokumen(String tglDokumen) {
        this.tglDokumen = tglDokumen;
    }
    public String getKeterangan() {
        return keterangan;
    }
    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }


    
}
