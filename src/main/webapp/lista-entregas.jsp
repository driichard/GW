<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Entregas - Rota Certa</title>
    <link rel="stylesheet" href="css/estilo.css">
</head>
<body>

<jsp:include page="cabecalho.jsp"/>

<main class="pagina">
    <div class="linha-titulo">
        <h1>Entregas</h1>
        <a class="botao" href="lancar-entrega">Nova entrega</a>
    </div>

    <c:if test="${not empty erro}">
        <p class="aviso">${erro}</p>
    </c:if>

    <table class="tabela">
        <thead>
            <tr>
                <th>Remetente</th>
                <th>Destinatário</th>
                <th>Origem</th>
                <th>Destino</th>
                <th>Status</th>
                <th>Ações</th>
            </tr>
        </thead>
        <tbody>
        <c:choose>
            <c:when test="${empty listaEntregas}">
                <tr>
                    <td colspan="6">Nenhuma entrega cadastrada</td>
                </tr>
            </c:when>
            <c:otherwise>
                <c:forEach var="entrega" items="${listaEntregas}">
                    <c:set var="classeStatus" value="status-pendente"/>
                    <c:if test="${entrega.status eq 'EM_ANDAMENTO'}">
                        <c:set var="classeStatus" value="status-andamento"/>
                    </c:if>
                    <c:if test="${entrega.status eq 'ENTREGUE'}">
                        <c:set var="classeStatus" value="status-entregue"/>
                    </c:if>
                    <c:if test="${entrega.status eq 'CANCELADA'}">
                        <c:set var="classeStatus" value="status-cancelada"/>
                    </c:if>
                    <tr>
                        <td>${entrega.remetente.nome}</td>
                        <td>${entrega.destinatario.nome}</td>
                        <td class="end">${entrega.origem.texto}</td>
                        <td class="end">${entrega.destino.texto}</td>
                        <td><span class="status ${classeStatus}">${entrega.status.descricao}</span></td>
                        <td>
                            <div class="acoes">
                                <c:if test="${entrega.status eq 'PENDENTE'}">
                                    <a class="botao-claro" href="lancar-entrega?acao=editar&id=${entrega.id}">Editar</a>
                                    <a class="botao-claro" href="lista-entregas?acao=iniciar&id=${entrega.id}">Iniciar</a>
                                </c:if>
                                <c:if test="${entrega.status eq 'EM_ANDAMENTO'}">
                                    <a class="botao-verde" href="lista-entregas?acao=concluir&id=${entrega.id}">Concluir</a>
                                </c:if>
                                <c:if test="${entrega.status ne 'ENTREGUE' and entrega.status ne 'CANCELADA'}">
                                    <a class="botao-claro" href="lista-entregas?acao=cancelar&id=${entrega.id}">Cancelar</a>
                                </c:if>
                                <c:if test="${entrega.status eq 'ENTREGUE' or entrega.status eq 'CANCELADA'}">
                                    <a class="botao-excluir" href="lista-entregas?acao=excluir&id=${entrega.id}">Excluir</a>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                    <tr>
                        <td class="detalhe-caixa" colspan="6">
                            <c:forEach var="item" items="${entrega.itens}">
                                <p>
                                    ${item.quantidade}x [${item.produto.codigo}]
                                    ${item.produto.nomeDoProduto}
                                    | Valor unitário: <span class="valor">R$ <fmt:formatNumber value="${item.valorUnitario}" minFractionDigits="2" maxFractionDigits="2"/></span>
                                </p>
                            </c:forEach>
                        </td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        </tbody>
    </table>
</main>

<script>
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
</script>

</body>
</html>
