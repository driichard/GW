package servlet;

import model.Entrega;
import model.ItemEntrega;
import model.Produto;
import service.ClienteService;
import service.EntregaService;
import service.ProdutoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet({"/lancar-entrega", "/lista-entregas"})
public class EntregaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        request.setAttribute("menuAtivo", "entregas");

        if ("/lista-entregas".equals(request.getServletPath())) {
            String acao = request.getParameter("acao");
            if ("excluir".equals(acao)) {
                excluir(request, response);
                return;
            }
            if ("iniciar".equals(acao) || "concluir".equals(acao) || "cancelar".equals(acao)) {
                atualizarStatus(request, response);
                return;
            }
            mostrarLista(request, response);
            return;
        }

        if ("editar".equals(request.getParameter("acao"))) {
            editar(request, response);
            return;
        }

        if (!"s".equals(request.getParameter("continuar"))) {
            request.getSession().removeAttribute("itensEntrega");
            request.getSession().removeAttribute("formEntregaRemetente");
            request.getSession().removeAttribute("formEntregaDestinatario");
            request.getSession().removeAttribute("entregaEdicaoId");
        }

        mostrarFormulario(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/lista-entregas".equals(request.getServletPath())) {
            doGet(request, response);
            return;
        }

        request.setCharacterEncoding("UTF-8");
        request.setAttribute("menuAtivo", "entregas");
        request.setAttribute("documentoRemetente", texto(request, "documentoRemetente"));
        request.setAttribute("documentoDestinatario", texto(request, "documentoDestinatario"));
        request.getSession().setAttribute("formEntregaRemetente", texto(request, "documentoRemetente"));
        request.getSession().setAttribute("formEntregaDestinatario", texto(request, "documentoDestinatario"));

        String acao = request.getParameter("acao");

        if ("adicionar".equals(acao)) {
            adicionarProduto(request, response);
            return;
        }

        if ("remover".equals(acao)) {
            removerProduto(request, response);
            return;
        }

        cadastrarEntrega(request, response);
    }

    private void cadastrarEntrega(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String documentoRemetente = texto(request, "documentoRemetente");
        String documentoDestinatario = texto(request, "documentoDestinatario");
        List<ItemEntrega> itens = itensDaSessao(request);

        try {
            List<String> erros = new EntregaService().salvar(
                    documentoRemetente,
                    documentoDestinatario,
                    itens,
                    idEdicao(request)
            );
            if (!erros.isEmpty()) {
                request.setAttribute("erros", erros);
                mostrarFormulario(request, response);
                return;
            }
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            mostrarFormulario(request, response);
            return;
        }

        request.getSession().removeAttribute("itensEntrega");
        request.getSession().removeAttribute("formEntregaRemetente");
        request.getSession().removeAttribute("formEntregaDestinatario");
        request.getSession().removeAttribute("entregaEdicaoId");
        response.sendRedirect("lista-entregas");
    }

    private void excluir(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = inteiro(request, "id");
        if (id == null) {
            request.setAttribute("erro", "Id inválido");
            mostrarLista(request, response);
            return;
        }

        try {
            new EntregaService().excluir(id);
            response.sendRedirect("lista-entregas");
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            mostrarLista(request, response);
        }
    }

    private void atualizarStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = inteiro(request, "id");
        String acao = request.getParameter("acao");
        if (id == null) {
            request.setAttribute("erro", "Id inválido");
            mostrarLista(request, response);
            return;
        }

        try {
            new EntregaService().atualizarStatus(id, acao);
            response.sendRedirect("lista-entregas");
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            mostrarLista(request, response);
        }
    }

    private void mostrarLista(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("listaEntregas", new EntregaService().listar());
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
        }

        request.getRequestDispatcher("lista-entregas.jsp").forward(request, response);
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = inteiro(request, "id");
        if (id == null) {
            request.setAttribute("erro", "Id inválido");
            request.getRequestDispatcher("lista-entregas").forward(request, response);
            return;
        }

        try {
            Entrega entrega = new EntregaService().buscarParaEditar(id);
            request.getSession().setAttribute("entregaEdicaoId", entrega.getId());
            request.getSession().setAttribute("itensEntrega", new ArrayList<>(entrega.getItens()));
            request.getSession().setAttribute("formEntregaRemetente", entrega.getRemetente().getDocumento());
            request.getSession().setAttribute("formEntregaDestinatario", entrega.getDestinatario().getDocumento());
            response.sendRedirect("lancar-entrega?continuar=s");
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            request.getRequestDispatcher("lista-entregas").forward(request, response);
        }
    }

    private Integer idEdicao(HttpServletRequest request) {
        Object valor = request.getSession().getAttribute("entregaEdicaoId");
        if (valor instanceof Integer) {
            return (Integer) valor;
        }
        return null;
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getAttribute("documentoRemetente") == null) {
            request.setAttribute("documentoRemetente", textoSessao(request, "formEntregaRemetente"));
            request.setAttribute("documentoDestinatario", textoSessao(request, "formEntregaDestinatario"));
        }

        if (idEdicao(request) != null) {
            request.setAttribute("editar", true);
        }

        try {
            request.setAttribute("listaClientes", new ClienteService().listar());
            request.setAttribute("listaProdutos", new ProdutoService().listar());
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
        }

        request.setAttribute("itens", itensDaSessao(request));
        request.getRequestDispatcher("form-entrega.jsp").forward(request, response);
    }

    private void adicionarProduto(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = texto(request, "codigo");
        Integer quantidade = inteiro(request, "quantidade");
        EntregaService entregaService = new EntregaService();
        List<String> errosProduto = entregaService.validarItem(codigo, quantidade);
        if (!errosProduto.isEmpty()) {
            request.setAttribute("erros", errosProduto);
            mostrarFormulario(request, response);
            return;
        }

        try {
            Produto produto = entregaService.buscarProduto(codigo);
            List<ItemEntrega> itens = itensDaSessao(request);
            entregaService.recusarProdutoRepetido(itens, codigo);
            itens.add(new ItemEntrega(produto, quantidade, produto.getValor()));
            response.sendRedirect("lancar-entrega?continuar=s");
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            mostrarFormulario(request, response);
        }
    }

    private void removerProduto(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer idProduto = inteiro(request, "idProduto");
        List<ItemEntrega> novaLista = new EntregaService().removerItem(itensDaSessao(request), idProduto);
        request.getSession().setAttribute("itensEntrega", novaLista);
        response.sendRedirect("lancar-entrega?continuar=s");
    }

    private String textoSessao(HttpServletRequest request, String nome) {
        Object valor = request.getSession().getAttribute(nome);
        if (valor == null) {
            return "";
        }
        return valor.toString();
    }

    @SuppressWarnings("unchecked")
    private List<ItemEntrega> itensDaSessao(HttpServletRequest request) {
        List<ItemEntrega> itens = (List<ItemEntrega>) request.getSession().getAttribute("itensEntrega");
        if (itens == null) {
            itens = new ArrayList<>();
            request.getSession().setAttribute("itensEntrega", itens);
        }
        return itens;
    }

    private String texto(HttpServletRequest request, String nome) {
        String valor = request.getParameter(nome);
        if (valor == null) {
            return "";
        }
        return valor.trim();
    }

    private Integer inteiro(HttpServletRequest request, String nome) {
        String valor = request.getParameter(nome);
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
