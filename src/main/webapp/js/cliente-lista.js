function formatarDocumento(n) {
    n = (n || "").replace(/\D/g, "");
    if (n.length <= 11) {
        return n.replace(/(\d{3})(\d{3})(\d{3})(\d{0,2})/, function (_, a, b, c, d) {
            return a + "." + b + "." + c + (d ? "-" + d : "");
        });
    }
    return n.replace(/(\d{2})(\d{3})(\d{3})(\d{4})(\d{0,2})/, function (_, a, b, c, d, e) {
        return a + "." + b + "." + c + "/" + d + (e ? "-" + e : "");
    });
}

function formatarTelefone(n) {
    n = (n || "").replace(/\D/g, "").slice(0, 11);
    if (n.length > 6) {
        return "(" + n.slice(0, 2) + ") " + n.slice(2, 7) + "-" + n.slice(7);
    }
    if (n.length > 2) {
        return "(" + n.slice(0, 2) + ") " + n.slice(2);
    }
    return n;
}

function formatarCep(n) {
    n = (n || "").replace(/\D/g, "").slice(0, 8);
    if (n.length === 8) {
        return n.slice(0, 5) + "-" + n.slice(5);
    }
    return n;
}

document.querySelectorAll("td.doc").forEach(function (td) {
    td.textContent = formatarDocumento(td.textContent.trim());
});
document.querySelectorAll("td.tel").forEach(function (td) {
    td.textContent = formatarTelefone(td.textContent.trim());
});
document.querySelectorAll("td.end").forEach(function (td) {
    td.textContent = td.textContent.replace(/CEP\s+([\d-]+)/, function (_, n) {
        return "CEP " + formatarCep(n);
    });
});
