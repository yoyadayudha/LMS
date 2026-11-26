(function () {
    var ctx = document.body.getAttribute("data-ctx");
    var form = document.getElementById("doc-form");
    var kodeInput = document.getElementById("doc-kode");
    var kodeDuplikat = false;


    function setError(inputId, errId, text){
        var input = document.getElementById(inputId);
        document.getElementById(errId).textContent = text;
        if(text) {
            input.classList.add("input-error");
        } else{
            input.classList.remove("input-error");
        }

        return text === "";
    }

    function cekWajib(inputId, errId, label, maxLen) {
        var v = document.getElementById(inputId).value.trim();
        if(v === ""){
            return setError(inputId, errId, label + " wajib diisi");
        }

        if(maxLen && v.length > maxLen){
            return setError(inputId, errId, label, + " maksimal " + maxLen + " karakter");
        }
        return setError(inputId, errId, "");
    }

    function cekKode(){
        var ok = cekWajib("doc-kode", "err-kode", "Kode Dokumen", 32);
        if(ok && kodeDuplikat){
            return setError("doc-kode", "err-kode", "Kode Dokumen sudah dipakai");
        }
        return ok;
    }

    function validasiSemua(){
        var a = cekKode();
        var b = cekWajib("doc-nama", "err-nama", "Nama Dokumen", 255);
        var c = cekWajib("doc-kategori", "err-kategori", "Kategori Dokumen");
        var d = cekWajib("doc-tipe", "err-tipe", "Tipe Dosir");

        return a && b && c && d;

    }

    form.addEventListener("submit", function(event){
        if(!validasiSemua()){
            event.preventDefault();
        }
    });

    document.getElementById("doc-nama").addEventListener("input", function() {
        cekWajib("doc-nama", "err-nama", "Nama Dokumen", 255);
    });
    document.getElementById("doc-kategori").addEventListener("change", function() {
        cekWajib("doc-kategori", "err-kategori", "Nama Kategori");
    });
    document.getElementById("doc-tipe").addEventListener("change", function() {
        cekWajib("doc-tipe", "err-tipe", "Tipe Dosir");
    });

    kodeInput.addEventListener("input", function () {
        kodeDuplikat = false;
        cekKode();
    });

    kodeInput.addEventListener("blur", function() {
    if(kodeInput.readOnly){
        return;
    }
    var kode = kodeInput.value.trim();
    if(kode === "") {
        return;
    }
    fetch(ctx + "/document.do?action=cekKode&&kodeDokumen=" + encodeURIComponent(kode))
        .then(function (r) { return r.text(); })
        .then(function (hasil){
            kodeDuplikat = (hasil.trim() === "ADA");
            cekKode();
        })
        .catch(function(){

        });
    });

}) ();