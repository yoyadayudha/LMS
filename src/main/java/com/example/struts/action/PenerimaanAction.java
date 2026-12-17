package com.example.struts.action;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import com.example.struts.db.CreditDao;
import com.example.struts.model.CreditApplication;

public class PenerimaanAction extends Action{

    private final CreditDao creditDao = new CreditDao();

    @Override
    public ActionForward execute(ActionMapping mapping,
                                ActionForm form,
                                HttpServletRequest request,
                                HttpServletResponse response) throws Exception {
                   
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("user") == null){
            return mapping.findForward("login");
        }

        List<CreditApplication> creditList = creditDao.listAllCredits();
        request.setAttribute("creditList", creditList);

        return mapping.findForward("list");
    }
}
