document.addEventListener("DOMContentLoaded", function () {
    var telefone = document.getElementById("telefone");
    var documento = document.getElementById("documento");
    var cep = document.getElementById("cep");
    var form = document.querySelector("form.formulario");
    var telAnterior = "";
    var docAnterior = "";
    var cepAnterior = "";

    telefone.addEventListener("input", function (e) {
        var n = this.value.replace(/\D/g, "").slice(0, 11);

        if (e.inputType && e.inputType.indexOf("delete") === 0 && n.length === telAnterior.length && n.length > 0) {
            n = n.slice(0, -1);
        }
        telAnterior = n;

        if (n.length > 6) {
            this.value = "(" + n.slice(0, 2) + ") " + n.slice(2, 7) + "-" + n.slice(7);
        } else if (n.length > 2) {
            this.value = "(" + n.slice(0, 2) + ") " + n.slice(2);
        } else if (n.length > 0) {
            this.value = "(" + n;
        } else {
            this.value = "";
        }
    });

    cep.addEventListener("input", function (e) {
        var n = this.value.replace(/\D/g, "").slice(0, 8);

        if (e.inputType && e.inputType.indexOf("delete") === 0 && n.length === cepAnterior.length && n.length > 0) {
            n = n.slice(0, -1);
        }
        cepAnterior = n;

        if (n.length > 5) {
            this.value = n.slice(0, 5) + "-" + n.slice(5);
        } else {
            this.value = n;
        }
    });

    if (cep.value) {
        var nCep = cep.value.replace(/\D/g, "").slice(0, 8);
        cepAnterior = nCep;
        if (nCep.length > 5) {
            cep.value = nCep.slice(0, 5) + "-" + nCep.slice(5);
        } else {
            cep.value = nCep;
        }
    }

    documento.addEventListener("input", function (e) {
        var n = this.value.replace(/\D/g, "").slice(0, 14);

        if (e.inputType && e.inputType.indexOf("delete") === 0 && n.length === docAnterior.length && n.length > 0) {
            n = n.slice(0, -1);
        }
        docAnterior = n;

        if (n.length <= 11) {
            if (n.length > 9) {
                this.value = n.slice(0, 3) + "." + n.slice(3, 6) + "." + n.slice(6, 9) + "-" + n.slice(9);
            } else if (n.length > 6) {
                this.value = n.slice(0, 3) + "." + n.slice(3, 6) + "." + n.slice(6);
            } else if (n.length > 3) {
                this.value = n.slice(0, 3) + "." + n.slice(3);
            } else {
                this.value = n;
            }
        } else {
            this.value = n.slice(0, 2) + "." + n.slice(2, 5) + "." + n.slice(5, 8)
                + "/" + n.slice(8, 12) + "-" + n.slice(12);
        }
    });

    form.addEventListener("submit", function () {
        telefone.value = telefone.value.replace(/\D/g, "");
        documento.value = documento.value.replace(/\D/g, "");
        cep.value = cep.value.replace(/\D/g, "");
    });
});
