package com.batch;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

import com.example.struts.db.CreditDao;
import com.example.struts.model.CreditApplication;
import com.example.struts.model.CreditDocument;

public class LosWriteBackBatchJob {

    private final CreditDao creditDao = new CreditDao();

    public static void main(String[] args) {
        new LosWriteBackBatchJob().run();
    }

    public void run() {
        System.out.println("=== BATCH JOB WRITE BACK KE LOS MULAI ===");

        List<CreditApplication> submittedList = creditDao.listSubmittedCredits();
        if (submittedList.isEmpty()) {
            System.out.println("Tidak ada data SUBMITTED untuk ditulis ke file.");
            return;
        }

        File folder = new File("writeback");
        if (!folder.exists()) {
            folder.mkdirs();
        }

        int sukses = 0;
        for (CreditApplication credit : submittedList) {
            try {
                List<CreditDocument> docs = creditDao.listDocumentsByRef(credit.getNoReferensi());

                String safeName = credit.getNoReferensi().replaceAll("[^a-zA-Z0-9_-]", "_");
                File outFile = new File(folder, safeName + ".txt");

                try (PrintWriter writer = new PrintWriter(new FileWriter(outFile, false))) {
                    writer.println("=== WRITE BACK LMS KE LOS ===");
                    writer.println("No Referensi   : " + credit.getNoReferensi());
                    writer.println("Tipe Produk    : " + credit.getTipeProduk());
                    writer.println("ID Customer    : " + credit.getIdCustomer());
                    writer.println("Nama Debitur   : " + credit.getNamaDebitur());
                    writer.println("Nama AO        : " + credit.getUserAo());
                    writer.println("Tipe Pinjaman  : " + credit.getNamaTipePinjaman());
                    writer.println("Plafond        : " + credit.getPlafond());
                    writer.println("Status         : SUBMITTED");
                    writer.println();
                    writer.println("=== DAFTAR DOKUMEN ===");

                    int no = 1;
                    for (CreditDocument doc : docs) {
                        writer.println(no + ". " + doc.getNamaDokumen() + " (" + doc.getKategoriDokumen() + ")");
                        writer.println("   Kode Dokumen : " + doc.getKodeDokumen());
                        writer.println("   No Dokumen   : " + doc.getNoDokumen());
                        writer.println("   Tgl Dokumen  : " + doc.getTglDokumen());
                        writer.println("   Keterangan   : " + doc.getKeterangan());
                        no++;
                    }
                }

                creditDao.updateCredit(credit.getNoReferensi(), "EXPORTED");
                sukses++;
                System.out.println("Berhasil write file: " + outFile.getPath());

            } catch (Exception e) {
                System.out.println("Gagal proses " + credit.getNoReferensi() + ": " + e.getMessage());
            }
        }

        System.out.println("=== BATCH JOB SELESAI. Total di-export: " + sukses + " ===");
    }
}