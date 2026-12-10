package com.example.struts.db;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.struts.model.Document;
import com.ibatis.sqlmap.client.SqlMapClient;

public class DocumentDao {

    private final SqlMapClient sqlMap = SqlMapClientFactory.getSqlMapClient();

    @SuppressWarnings ("unchecked")
    public List<Document> list(){
        try{
            return sqlMap.queryForList("selectAllDocuments");
        } catch (SQLException e){
            throw new DataAccessException("list dokumen gagal", e);
        }
    }

    public Document findById(String kodeDokumen){
        try{
            return (Document) sqlMap.queryForObject("selectDocumentById", kodeDokumen);
        } catch (SQLException e){
            throw new DataAccessException("cari dokumen gagal", e);
        }
    }

    public void insert(Document d){
        try{
            sqlMap.insert("insertDocument", d);
        } catch (SQLException e){
            throw new DataAccessException("tambah dokumen gagal", e);
        }
    }

    public void update(Document d){
        try{
            sqlMap.update("updateDocument", d);
        } catch (SQLException e){
            throw new DataAccessException("ubah dokumen gagal", e);
        }
    }

    public void delete(String kodeDokumen){
        try{
            sqlMap.delete("deleteDocument", kodeDokumen);
        } catch (SQLException e){
            throw new DataAccessException("hapus dokumen gagal", e);
        }
    }

    public void initSchemaAndSeed(){
        try (Connection conn = sqlMap.getDataSource().getConnection();
            Statement st = conn.createStatement()){
            st.execute(
                "CREATE TABLE IF NOT EXISTS DOCUMENT ("
                + " kode_dokumen VARCHAR(32) PRIMARY KEY,"
                + " nama_dokumen VARCHAR(255),"
                + " kategori_dokumen VARCHAR(100),"
                + " tipe_dosir VARCHAR(100),"
                + " aktif BOOLEAN)");
        } catch (SQLException e){
            throw new DataAccessException("buat tabel dokumen gagal", e);
        }
    }

    public int countAll() {
        try {
            Integer total = (Integer) sqlMap.queryForObject("countAllDocuments");
            return total == null ? 0 : total.intValue();
        } catch (SQLException e) {
            throw new DataAccessException("hitung dokumen gagal", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<Document> list(int limit, int offset) {
        try {
            Map<String, Integer> params = new HashMap<>();
            params.put("limit", limit);
            params.put("offset", offset);
            return sqlMap.queryForList("selectDocumentsPaged", params);
        } catch (SQLException e) {
            throw new DataAccessException("list dokumen paged gagal", e);
        }
    }

    public int countAll(String q){
        try{
            Map<String, Object> params = bikinParams(q, 0, 0);
            Integer total = (Integer) sqlMap.queryForObject("countDocuments", params);
            return total == null ? 0 : total.intValue();
        } catch (SQLException e){
            throw new DataAccessException("hitung dokumen (search) gagal", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<Document> list(String q, int limit, int offset){
        try{
            Map<String, Object> params = bikinParams(q, limit, offset);
            return sqlMap.queryForList("searchDocumentsPaged", params);
        }catch (SQLException e){
            throw new DataAccessException("list dokumen (search) gagal", e);
        }
    }

    private Map<String, Object> bikinParams(String q, int limit, int offset){
        Map<String, Object> params = new HashMap<>();
        if(q != null && !q.trim().isEmpty()){
            String kata = q.trim().toLowerCase();
            params.put("q", kata);
            params.put("cari", "%" + kata + "%");
        }
        params.put("limit", limit);
        params.put("offset", offset);
        return params;
    }

    @SuppressWarnings ("unchecked")
    public List<Document> listMandatoryActive(){
        try{
            return sqlMap.queryForList("selectMandatoryActiveDocuments");
        } catch (SQLException e){
            throw new DataAccessException("list dokumen wajiv gagal", e);
        }
    }

    @SuppressWarnings ("unchecked")
    public List<Document> listActive(){
        try{
            return sqlMap.queryForList("selectAllActiveDocuments");
        } catch (SQLException e){
            throw new DataAccessException("list dokumen wajiv gagal", e);
        }
    }

}
