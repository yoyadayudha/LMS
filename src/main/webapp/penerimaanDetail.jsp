<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://struts.apache.org/tags-html" prefix="html" %>
<%@ taglib uri="http://struts.apache.org/tags-bean" prefix="bean" %>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <title>Detail Penerimaan Dokumen</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/style.css">
</head>
<body>
    <div class="navbar">
        <strong>Struts 1 + Java 21 Demo</strong>
        <div>
            <a href="<%=request.getContextPath()%>/welcome.do">Home</a>
            <a href="<%=request.getContextPath()%>/document.do" id="nav-documents">Tipe Dokumen</a>
            <a href="<%=request.getContextPath()%>/penerimaan.do" id="nav-penerimaan">Penerimaan Dokumen</a>
            <logic:present name="user" scope="session">
                <a href="<%=request.getContextPath()%>/logout.do" id="nav-logout"><bean:message key="login.logout"/></a>
            </logic:present>
            <logic:notPresent name="user" scope="session">
                <a href="<%=request.getContextPath()%>/showLogin.do" id="nav-login">Login</a>
            </logic:notPresent>
        </div>
    </div>

    <div class="container">
        <logic:notEmpty name="flash">
            <div class="success-message" style="margin-bottom: 1rem;">
                <logic:equal name="flash" value="added">Dokumen berhasil ditambahkan ke daftar.</logic:equal>
                <logic:equal name="flash" value="duplicate">Dokumen tersebut sudah ada di daftar.</logic:equal>
                <logic:equal name="flash" value="submitted">Data dokumen berhasil disimpan &amp; disubmit.</logic:equal>
            </div>
        </logic:notEmpty>

        <!-- Card 1: Info Detail Kredit -->
        <div class="card" style="margin-bottom: 1rem;">
            <h3>Detail Penerimaan Dokumen</h3>
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem; margin-top: 0.75rem;">
                <div><strong>Tipe Produk:</strong> <span class="badge"><bean:write name="credit" property="tipeProduk"/></span></div>
                <div><strong>No Referensi:</strong> <bean:write name="credit" property="noReferensi"/></div>
                <div><strong>Nama Debitur:</strong> <bean:write name="credit" property="namaDebitur"/></div>
                <div><strong>Tipe Pinjaman:</strong> <bean:write name="credit" property="namaTipePinjaman"/></div>
                <div><strong>Nama AO:</strong> <bean:write name="credit" property="userAo"/></div>
                <div><strong>Status:</strong> <span class="badge"><bean:write name="credit" property="status"/></span></div>
            </div>
        </div>

        <!-- Card 2: Search, Tabel Fillable, Pagination, Submit & Add Dokumen -->
        <div class="card">
            <h3>List Dokumen</h3>

            <!-- Form 1: Search Dokumen -->
            <form action="<%=request.getContextPath()%>/penerimaan.do" method="get" style="margin-bottom: 1rem;">
                <input type="hidden" name="action" value="detail"/>
                <input type="hidden" name="noReferensi" value="<bean:write name="credit" property="noReferensi"/>"/>
                <input type="text" name="q" id="search-q" class="form-control"
                       placeholder="Cari nama atau kategori dokumen"
                       value="<bean:write name="q"/>"/>
                <button type="submit" id="btn-search" class="btn btn-primary">Cari</button>
                <a href="<%=request.getContextPath()%>/penerimaan.do?action=detail&noReferensi=<bean:write name="credit" property="noReferensi"/>"
                   id="btn-search-reset" class="btn btn-secondary">Reset</a>
            </form>

            <!-- Form 2: Tabel Fillable + Tombol Submit Dokumen -->
            <form action="<%=request.getContextPath()%>/penerimaan.do" method="post">
                <input type="hidden" name="action" value="submitDoc"/>
                <input type="hidden" name="noReferensi" value="<bean:write name="credit" property="noReferensi"/>"/>

                <table>
                    <thead>
                        <tr>
                            <th>Nama Dokumen</th>
                            <th>Kategori Dokumen</th>
                            <th>No Dokumen</th>
                            <th>Tgl Dokumen</th>
                            <th>Keterangan</th>
                        </tr>
                    </thead>
                    <tbody>
                        <logic:notEmpty name="docList">
                            <logic:iterate name="docList" id="doc">
                                <tr>
                                    <td>
                                        <input type="hidden" name="docId" value="<bean:write name="doc" property="id"/>"/>
                                        <bean:write name="doc" property="namaDokumen"/>
                                    </td>
                                    <td><bean:write name="doc" property="kategoriDokumen"/></td>
                                    <td>
                                        <input type="text"
                                               name="noDokumen_<bean:write name="doc" property="id"/>"
                                               value="<bean:write name="doc" property="noDokumen"/>"
                                               class="form-control" placeholder="No Dokumen"/>
                                    </td>
                                    <td>
                                        <input type="date"
                                               name="tglDokumen_<bean:write name="doc" property="id"/>"
                                               value="<bean:write name="doc" property="tglDokumen"/>"
                                               class="form-control"/>
                                    </td>
                                    <td>
                                        <input type="text"
                                               name="keterangan_<bean:write name="doc" property="id"/>"
                                               value="<bean:write name="doc" property="keterangan"/>"
                                               class="form-control" placeholder="Keterangan"/>
                                    </td>
                                </tr>
                            </logic:iterate>
                        </logic:notEmpty>
                        <logic:empty name="docList">
                            <tr>
                                <td colspan="5" style="text-align: center; color: #64748b;">
                                    Belum ada dokumen pada kredit ini.
                                </td>
                            </tr>
                        </logic:empty>
                    </tbody>
                </table>

                <!-- Pagination -->
                <div id="pagination" style="margin-top: 1rem; display: flex; gap: 0.5rem; align-items: center;">
                    <logic:equal name="hasPrev" value="true">
                        <a id="btn-prev" class="btn btn-secondary"
                           href="<%=request.getContextPath()%>/penerimaan.do?action=detail&noReferensi=<bean:write name="credit" property="noReferensi"/>&page=<bean:write name="prevPage"/>&q=<bean:write name="qEnc"/>">&lt;-</a>
                    </logic:equal>
                    <logic:notEqual name="hasPrev" value="true">
                        <span id="btn-prev" class="btn btn-secondary" style="opacity:0.5; pointer-events:none;">&lt;-</span>
                    </logic:notEqual>

                    <span id="page-info">
                        Halaman <bean:write name="halaman"/> dari <bean:write name="totalHalaman"/>
                        (<bean:write name="totalData"/> data)
                    </span>

                    <logic:equal name="hasNext" value="true">
                        <a id="btn-next" class="btn btn-secondary"
                           href="<%=request.getContextPath()%>/penerimaan.do?action=detail&noReferensi=<bean:write name="credit" property="noReferensi"/>&page=<bean:write name="nextPage"/>&q=<bean:write name="qEnc"/>">-&gt;</a>
                    </logic:equal>
                    <logic:notEqual name="hasNext" value="true">
                        <span id="btn-next" class="btn btn-secondary" style="opacity:0.5; pointer-events:none;">-&gt;</span>
                    </logic:notEqual>
                </div>

                <!-- Tombol Submit Dokumen & Kembali -->
                <div style="margin-top: 1rem; display: flex; gap: 0.5rem;">
                    <button type="submit" id="btn-submit-doc" class="btn btn-primary">Submit Dokumen</button>
                    <a href="<%=request.getContextPath()%>/penerimaan.do" class="btn btn-secondary">Kembali</a>
                </div>
            </form>

            <!-- Form 3: Add Dokumen (ambil dari master documentList.jsp yang aktif) -->
            <form action="<%=request.getContextPath()%>/penerimaan.do" method="post"
                  style="margin-top: 1.5rem; padding-top: 1rem; border-top: 1px solid #e2e8f0; display: flex; gap: 0.5rem; align-items: center;">
                <input type="hidden" name="action" value="addDoc"/>
                <input type="hidden" name="noReferensi" value="<bean:write name="credit" property="noReferensi"/>"/>

                <select name="kodeDokumen" class="form-control" required="required" style="max-width: 350px;">
                    <option value="">-- Pilih Dokumen dari Master --</option>
                    <logic:iterate name="masterDocs" id="m">
                        <option value="<bean:write name="m" property="kodeDokumen"/>">
                            <bean:write name="m" property="namaDokumen"/> (<bean:write name="m" property="kategoriDokumen"/>)
                        </option>
                    </logic:iterate>
                </select>
                <button type="submit" id="btn-add-doc" class="btn btn-secondary">Add Dokumen</button>
            </form>
        </div>
    </div>
</body>
</html>