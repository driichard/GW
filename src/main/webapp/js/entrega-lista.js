function formatarCep(n) {
    n = (n || "").replace(/\D/g, "").slice(0, 8);
    if (n.length === 8) {
        return n.slice(0, 5) + "-" + n.slice(5);
    }
    return n;
}

document.querySelectorAll("td.end").forEach(function (td) {
    td.textContent = td.textContent.replace(/CEP\s+([\d-]+)/, function (_, n) {
        return "CEP " + formatarCep(n);
    });
});
