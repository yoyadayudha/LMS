package com.example.struts.action;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionRedirect;

import com.example.struts.db.CreditDao;
import com.example.struts.db.DocumentDao;
import com.example.struts.model.CreditApplication;
import com.example.struts.model.CreditDocument;
import com.example.struts.model.Document;

public class PenerimaanAction extends Action{
    
    private final CreditDao creditDao = new CreditDao();
    private final DocumentDao documentDao = new DocumentDao();
    private static final int PER_HALAMAN = 5;

    @Override
    public ActionForward execute(ActionMapping mapping,
                                ActionForm form,
                                HttpServletRequest request,
                                HttpServletResponse response) throws Exception {
                   
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("user") == null){
            return mapping.findForward("login");
        }

        String action = request.getParameter("action");
            if("detail".equals(action)){
                return showDetail(mapping, request);
            }
            if("addDoc".equals(action)){
                return addDocument(mapping, request);
            }
            if("submitDoc".equals(action)){
                return submitDocuments(mapping, request);
            }

            return showList(mapping,request);
        }

        
        private ActionForward showList(ActionMapping mapping, HttpServletRequest request)
        throws Exception {
            String q = clean(request.getParameter("q"));
            String qEnc = URLEncoder.encode(q, StandardCharsets.UTF_8.name());
            int halaman = parsePage(request.getParameter("page"));
            
            int totalData = creditDao.countCredits(q);
            
            int totalHalaman = (totalData + PER_HALAMAN - 1) / PER_HALAMAN;
            if(totalHalaman < 1) totalHalaman = 1;
            if(halaman > totalHalaman) halaman = totalHalaman;
            
            int offset = (halaman - 1) * PER_HALAMAN;
            
            List<CreditApplication> creditList = creditDao.listCredits(q, PER_HALAMAN, offset);
            
            request.setAttribute("creditList", creditList);
            setPaginationAttributes(request, q, qEnc, halaman, totalHalaman, totalData);
            return mapping.findForward("list");
        }
        
        private ActionForward showDetail(ActionMapping mapping, HttpServletRequest request) throws Exception{
            String noReferensi = clean(request.getParameter("noReferensi"));
            CreditApplication credit = creditDao.findByRef(noReferensi);

            if(credit == null){
                return mapping.findForward("redirectList");
            }

            String q = clean(request.getParameter("q"));
            String qEnc =  URLEncoder.encode(q, StandardCharsets.UTF_8.name());
            int halaman = parsePage(request.getParameter("page"));

            int totalData = creditDao.countCreditDocuments(noReferensi, q);
            
            int totalHalaman = (totalData + PER_HALAMAN - 1) / PER_HALAMAN;
            if(totalHalaman < 1) totalHalaman = 1;
            if(halaman > totalHalaman) halaman = totalHalaman;
            
            int offset = (halaman - 1) * PER_HALAMAN;
            
            List<CreditDocument> docList = creditDao.listDocumentsPaged(noReferensi, q, PER_HALAMAN, offset);
            List<Document> masterDocs = documentDao.listActive();
            
            request.setAttribute("credit", credit);
            request.setAttribute("docList", docList);
            request.setAttribute("masterDocs", masterDocs);
        
            HttpSession session = request.getSession();
            Object flash = session.getAttribute("flash");
            if (flash != null) {
                request.setAttribute("flash", flash);
                session.removeAttribute("flash");
            }
            setPaginationAttributes(request, q, qEnc, halaman, totalHalaman, totalData);
            return mapping.findForward("detail");

        }

        private ActionForward addDocument(ActionMapping mapping, HttpServletRequest request)
        throws Exception {
            String noReferensi = clean(request.getParameter("noReferensi"));
            String kodeDokumen = clean(request.getParameter("kodeDokumen"));

            String flash = "";
            if (!noReferensi.isEmpty()&&
            !kodeDokumen.isEmpty()){
                Document master = documentDao.findById(kodeDokumen);
                if(master!=null){
                    if(creditDao.existsDocument(noReferensi, kodeDokumen)){
                        flash = "duplicate";
                    } else{
                        CreditDocument cd = new CreditDocument();

                        cd.setNoReferensi(noReferensi);
                        cd.setKodeDokumen(master.getKodeDokumen());
                        cd.setNamaDokumen(master.getNamaDokumen());
                        cd.setKategoriDokumen(master.getKategoriDokumen());
                        cd.setNoDokumen("");
                        cd.setTglDokumen("");
                        cd.setKeterangan("");
                        creditDao.insertCreditDocument(cd);
                        flash = "added";
                    }
                }
            }

            ActionRedirect redirect = new ActionRedirect(mapping.findForward("detail"));
            redirect.setPath("/penerimaan.do");
            redirect.addParameter("action", "detail");
            redirect.addParameter("noReferensi", noReferensi);
            if (!flash.isEmpty()) {
                request.getSession().setAttribute("flash", flash);
            }

            return redirect;

        }

        private ActionForward submitDocuments(ActionMapping mapping, HttpServletRequest request)
        throws Exception {
            String noReferensi = clean(request.getParameter("noReferensi"));
            String[] docIds = request.getParameterValues("docId");

            if(docIds != null){
                for(String idStr : docIds){

                    String noDok = clean(request.getParameter("noDokumen_" + idStr));
                    String tglDok = clean(request.getParameter("tglDokumen_" + idStr));
                    String ket = clean(request.getParameter("keterangan_" + idStr));
                    
                    if (noDok.isEmpty() || tglDok.isEmpty() || ket.isEmpty()){
                        request.getSession().setAttribute("flash", "emptyFields");
                        ActionRedirect redirect = new ActionRedirect(mapping.findForward("detail"));
                        redirect.setPath("/penerimaan.do");
                        redirect.addParameter("action", "detail");
                        redirect.addParameter("noReferensi", noReferensi);
                        return redirect;
                    }
                    
                    Long id = Long.valueOf(idStr);
                    CreditDocument cd = new CreditDocument();
                    cd.setId(id);
                    
                    cd.setNoDokumen(clean(request.getParameter("noDokumen_" + idStr)));
                    cd.setTglDokumen(clean(request.getParameter("tglDokumen_" + idStr)));
                    cd.setKeterangan(clean(request.getParameter("keterangan_" + idStr)));
                    
                    creditDao.updateCreditDocument(cd);
                    
                }
            }

            if(!noReferensi.isEmpty()){
                creditDao.updateCredit(noReferensi, "SUBMITTED");
            }

           return mapping.findForward("redirectList");

        }

        private void setPaginationAttributes(HttpServletRequest request,
            String q, String qEnc, int halaman, int totalHalaman, int totalData
        ){
            request.setAttribute("q", q);
            request.setAttribute("qEnc", qEnc);
            request.setAttribute("halaman", halaman);
            request.setAttribute("totalHalaman", totalHalaman);
            request.setAttribute("totalData", totalData);
            request.setAttribute("hasPrev", halaman > 1);
            request.setAttribute("hasNext", halaman < totalHalaman);
            request.setAttribute("prevPage", halaman - 1);
            request.setAttribute("nextPage", halaman + 1);
        }

        

        private int parsePage(String param){
        int halaman = 1;
        try{
            if(param != null && !param.isEmpty()){
                halaman = Integer.parseInt(param);
            }
        }catch (NumberFormatException ignored){
        }
           return halaman < 1 ? 1 : halaman;
        }

        private String clean(String value){
            return value == null ? "" : value.trim();
        }

    }

