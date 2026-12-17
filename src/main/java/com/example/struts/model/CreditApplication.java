package com.example.struts.model;

import java.io.Serializable;

public class CreditApplication {
    private static final long serialVersionUID = 1L;

    private String noReferensi;
    private String tipeProduk;
    private String idCustomer;
    private String namaDebitur;
    private String userAo;
    private String kodeTipePinjaman;
    private String namaTipePinjaman;
    private double plafond;
    private String status;

    public CreditApplication() {
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }
    public String getNoReferensi() {
        return noReferensi;
    }
    public void setNoReferensi(String noReferensi) {
        this.noReferensi = noReferensi;
    }
    public String getTipeProduk() {
        return tipeProduk;
    }
    public void setTipeProduk(String tipeProduk) {
        this.tipeProduk = tipeProduk;
    }
    public String getIdCustomer() {
        return idCustomer;
    }
    public void setIdCustomer(String idCustomer) {
        this.idCustomer = idCustomer;
    }
    public String getNamaDebitur() {
        return namaDebitur;
    }
    public void setNamaDebitur(String namaDebitur) {
        this.namaDebitur = namaDebitur;
    }
    public String getUserAo() {
        return userAo;
    }
    public void setUserAo(String userAo) {
        this.userAo = userAo;
    }
    public String getKodeTipePinjaman() {
        return kodeTipePinjaman;
    }
    public void setKodeTipePinjaman(String kodeTipePinjaman) {
        this.kodeTipePinjaman = kodeTipePinjaman;
    }
    public String getNamaTipePinjaman() {
        return namaTipePinjaman;
    }
    public void setNamaTipePinjaman(String namaTipePinjaman) {
        this.namaTipePinjaman = namaTipePinjaman;
    }
    public double getPlafond() {
        return plafond;
    }
    public void setPlafond(double plafond) {
        this.plafond = plafond;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    
}
