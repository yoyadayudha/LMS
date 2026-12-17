package com.example.struts.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.struts.model.CreditApplication;
import com.example.struts.model.CreditDocument;
import com.example.struts.model.Document;
import com.ibatis.sqlmap.client.SqlMapClient;

public class CreditDao {
    private final SqlMapClient sqlMap = SqlMapClientFactory.getSqlMapClient();

    public void initSchema() {
        try (Connection conn = sqlMap.getDataSource().getConnection();
                Statement st = conn.createStatement()) {
            st.execute(
                    "CREATE TABLE IF NOT EXISTS CREDIT_APPLICATION ("
                            + " no_referensi VARCHAR(64) PRIMARY KEY,"
                            + " tipe_produk VARCHAR(50),"
                            + " id_customer VARCHAR(64),"
                            + " nama_debitur VARCHAR(255),"
                            + " user_ao VARCHAR(100),"
                            + " kode_tipe_pinjaman VARCHAR(64),"
                            + " nama_tipe_pinjaman VARCHAR(255),"
                            + " plafond DOUBLE,"
                            + " status VARCHAR(32))");
            st.execute(
                    "CREATE TABLE IF NOT EXISTS CREDIT_DOCUMENT ("
                            + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                            + " no_referensi VARCHAR(64),"
                            + " kode_dokumen VARCHAR(32),"
                            + " nama_dokumen VARCHAR(255),"
                            + " kategori_dokumen VARCHAR(100),"
                            + " no_dokumen VARCHAR(100),"
                            + " tgl_dokumen VARCHAR(20),"
                            + " keterangan VARCHAR(500))");
            conn.commit();
        } catch (SQLException e) {
            throw new DataAccessException("buat tabel kredit gagal", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<CreditApplication> listAllCredits() {
        try {
            return sqlMap.queryForList("selectAllCreditApplications");
        } catch (SQLException e) {
            throw new DataAccessException("list kredit gagal", e);
        }
    }

    public CreditApplication findByRef(String noReferensi) {
        try {
            return (CreditApplication) sqlMap.queryForObject("selectCreditApplicationByRef", noReferensi);
        } catch (SQLException e) {
            throw new DataAccessException("cari kredit gagal", e);
        }
    }

    public void insertCredit(CreditApplication app) {
        try {
            sqlMap.insert("insertCreditApplication", app);
        } catch (SQLException e) {
            throw new DataAccessException("simpan kredit gagal", e);
        }
    }

    public void updateCredit(String noReferensi, String status) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("noReferensi", noReferensi);
            params.put("status", status);
            sqlMap.update("updateCreditApplicationStatus", params);
        } catch (SQLException e) {
            throw new DataAccessException("update status kredit gagal", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<CreditDocument> listDocumentsByRef(String noReferensi) {
        try {
            return sqlMap.queryForList("selectCreditDocumentsByRef", noReferensi);
        } catch (SQLException e) {
            throw new DataAccessException("cari kredit gagal", e);
        }
    }

    public boolean existsDocument(String noReferensi, String kodeDokumen) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("noReferensi", noReferensi);
            params.put("kodeDokumen", kodeDokumen);
            Integer count = (Integer) sqlMap.queryForObject("countCreditDocumentByRefAndKode", params);
            return count != null && count > 0;
        } catch (SQLException e) {
            throw new DataAccessException("cek dokumen kredit gagal", e);
        }
    }

    public void insertCreditDocument(CreditDocument doc) {
        try {
            sqlMap.insert("insertCreditDocument", doc);
        } catch (SQLException e) {
            throw new DataAccessException("tambah dokumen kredit gagal", e);
        }
    }

    public void updateCreditDocument(CreditDocument doc) {
        try {
            sqlMap.update("updateCreditDocumentFields", doc);
        } catch (SQLException e) {
            throw new DataAccessException("update dokumen kredit gagal", e);
        }
    }

}
