package com.example.struts.action;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import com.example.struts.db.CreditDao;
import com.example.struts.db.DocumentDao;
import com.example.struts.model.CreditApplication;
import com.example.struts.model.CreditDocument;
import com.example.struts.model.Document;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ReceiveCreditAction extends Action {
    @Override
    public ActionForward execute(ActionMapping mapping,
            ActionForm form,
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            out.flush();
            return null;
        }

        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }

        String rawJson = sb.toString();
        if (rawJson.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("");
            out.flush();
            return null;
        }

        JsonObject json = new JsonParser().parse(rawJson).getAsJsonObject();

        String noReferensi = getString(json, "no_referensi");
        String tipeProduk = getString(json, "tipe_produk");
        String idCustomer = getString(json, "id_customer");
        String namaDebitur = getString(json, "nama_debitur");
        String userAo = getString(json, "user_ao");
        String kodeTipePinjaman = getString(json, "kode_tipe_pinjaman");
        String namaTipePinjaman = getString(json, "nama_tipe_pinjaman");
        double plafond = (json.has("plafond") && !json.get("plafond").isJsonNull())
                ? json.get("plafond").getAsDouble()
                : 0.0;

        System.out.println("data diterima LMS");
        System.out.println("No Referensi        : " + noReferensi);
        System.out.println("Tipe Produk         : " + tipeProduk);
        System.out.println("ID Customer         : " + idCustomer);
        System.out.println("Nama Debiturx`      : " + namaDebitur);
        System.out.println("User AO             : " + userAo);
        System.out.println("Kode Tipe Pinjaman  : " + kodeTipePinjaman);
        System.out.println("Nama Tipe Pinjaman  : " + namaTipePinjaman);
        System.out.println("Plafond             : " + plafond);

        CreditDao creditDao = new CreditDao();
        DocumentDao documentDao = new DocumentDao();

        if (creditDao.findByRef(noReferensi) == null){
            CreditApplication app = new CreditApplication();
            app.setNoReferensi(noReferensi);
            app.setTipeProduk(tipeProduk);
            app.setIdCustomer(idCustomer);
            app.setNamaDebitur(namaDebitur);
            app.setUserAo(userAo);
            app.setKodeTipePinjaman(kodeTipePinjaman);
            app.setNamaTipePinjaman(namaTipePinjaman);
            app.setPlafond(plafond);
            app.setStatus("PENDING");
            creditDao.insertCredit(app);
        }

        List<Document> mandatoryDocs = documentDao.listMandatoryActive();
            for (Document doc : mandatoryDocs){
                if(!creditDao.existsDocument(noReferensi, doc.getKodeDokumen())){
                    CreditDocument cd = new CreditDocument();
                    cd.setNoReferensi(noReferensi);
                    cd.setKodeDokumen(doc.getKodeDokumen());
                    cd.setNamaDokumen(doc.getNamaDokumen());

                    cd.setKategoriDokumen(doc.getKategoriDokumen());
                    cd.setNoDokumen("");
                    cd.setTglDokumen("");
                    cd.setKeterangan("");
                    creditDao.insertCreditDocument(cd);
                }
            }

        JsonObject reply = new JsonObject();
        reply.addProperty("status", "RECEIVED");
        reply.addProperty("no_referensi", noReferensi);
        reply.addProperty("message", "Data kredit berhasil diterima oleh LMS");

        response.setStatus(HttpServletResponse.SC_OK);
        out.print(reply.toString());
        out.flush();

        return null;

    }

    private String getString(JsonObject json, String key) {
        if (json.has(key) && !json.get(key).isJsonNull()) {
            return json.get(key).getAsString();
        }

        return "";
    }

}
