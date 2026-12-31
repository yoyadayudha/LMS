package com.batch;

import java.io.BufferedWriter;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.*;

import com.example.struts.db.CreditDao;
import com.example.struts.model.CreditApplication;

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

        SimpleDateFormat tglFormat = new SimpleDateFormat("MMddyyyy");
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File outFile = new File(folder, "writeback_" + timestamp + ".txt");

        String tglSubmit = tglFormat.format(new Date());

        List<CreditApplication> tertulis = new ArrayList<>();
            
        
        try(BufferedWriter writer = Files.newBufferedWriter(outFile.toPath(), StandardCharsets.UTF_8))
        {
        for (CreditApplication credit : submittedList) {
               String baris = String.join("~",
                credit.getNoReferensi(),
                "SUBMITTED",
                Objects.toString(credit.getUserAo(), ""),
                tglSubmit
               );

            writer.write(baris);
            writer.newLine();
            tertulis.add(credit);
            }

        }catch(Exception e){
            throw new RuntimeException("fail to write file: " + outFile.getPath(), e);
        }
            
        System.out.println("Berhasil write file: " + outFile.getPath());
            for (CreditApplication credit : tertulis) {
                try{
                    creditDao.updateCredit(credit.getNoReferensi(), "EXPORTED");
                }catch (Exception e) {
                    System.out.println("Gagal proses " + credit.getNoReferensi() + ": " + e.getMessage());
                }
        }
    }
}

