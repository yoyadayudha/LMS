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

    public int countCredits(String q) {
        try {
            Map<String, Object> params = bikinParams(q, 0, 0);
            Integer total = (Integer) sqlMap.queryForObject("countCredits", params);
            return total == null ? 0 : total.intValue();
        } catch (SQLException e) {
            throw new DataAccessException("hitung kredit (search) gagal", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<CreditApplication> listCredits(String q, int limit, int offset) {
        try {
            Map<String, Object> params = bikinParams(q, limit, offset);
            return sqlMap.queryForList("searchCreditsPaged", params);
        } catch (SQLException e) {
            throw new DataAccessException("list kredit paged gagal", e);
        }
    }

    private Map<String, Object> bikinParams(String q, int limit, int offset) {
        Map<String, Object> params = new HashMap<>();
        if (q != null && !q.trim().isEmpty()) {
            String kata = q.trim().toLowerCase();
            params.put("q", kata);
            params.put("cari", "%" + kata + "%");
        }
        params.put("limit", limit);
        params.put("offset", offset);
        return params;
    }

    public int countCreditDocuments(String noReferensi, String q) {
        try {
            Map<String, Object> params = bikinParams(q, 0, 0);
            params.put("noReferensi", noReferensi);
            Integer total = (Integer) sqlMap.queryForObject("countCreditDocuments", params);
            return total == null ? 0 : total.intValue();
        } catch (SQLException e) {
            throw new DataAccessException("hitung dokumen kredit gagal", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<CreditDocument> listDocumentsPaged(String noReferensi, String q, int limit, int offset) {
        try {
            Map<String, Object> params = bikinParams(q, limit, offset);
            params.put("noReferensi", noReferensi);
            return sqlMap.queryForList("searchCreditDocumentsPaged", params);
        } catch (SQLException e) {
            throw new DataAccessException("list dokumen kredit paged gagal", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<CreditApplication> listSubmittedCredits() {
        try {
            return sqlMap.queryForList("selectSubmittedCredits");
        } catch (SQLException e) {
            throw new DataAccessException("list kredit submitted gagal", e);
        }
    }

}
