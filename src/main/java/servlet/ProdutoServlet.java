package servlet;

import model.Produto;
import service.ProdutoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet({"/lancar-produto", "/lista-produtos"})
public class ProdutoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        request.setAttribute("menuAtivo", "produtos");

        if ("/lista-produtos".equals(request.getServletPath())) {
            mostrarLista(request, response);
            return;
        }

        if ("editar".equals(request.getParameter("acao"))) {
            editar(request, response);
            return;
        }

        request.getRequestDispatcher("form-produto.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        request.setAttribute("menuAtivo", "produtos");

        if ("/lista-produtos".equals(request.getServletPath())) {
            if ("excluir".equals(request.getParameter("acao"))) {
                excluir(request, response);
                return;
            }
            mostrarLista(request, response);
            return;
        }

        if ("atualizarProduto".equals(request.getParameter("acao"))) {
            atualizarProduto(request, response);
            return;
        }

        cadastrarProduto(request, response);
    }

    private void cadastrarProduto(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Produto produto = montarProduto(request, 0);
        ProdutoService produtoService = new ProdutoService();
        List<String> erros = produtoService.validar(produto);
        if (!erros.isEmpty()) {
            request.setAttribute("erros", erros);
            request.setAttribute("produto", produto);
            request.getRequestDispatcher("form-produto.jsp").forward(request, response);
            return;
        }

        try {
            produtoService.salvar(produto);
            response.sendRedirect("lista-produtos");
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            request.setAttribute("produto", produto);
            request.getRequestDispatcher("form-produto.jsp").forward(request, response);
        }
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = inteiro(request, "id");
        if (id == null) {
            request.setAttribute("erro", "Id inválido");
            request.getRequestDispatcher("lista-produtos").forward(request, response);
            return;
        }

        try {
            Produto produto = new ProdutoService().buscarPorId(id);
            if (produto == null) {
                request.setAttribute("erro", "Produto não encontrado");
                request.getRequestDispatcher("lista-produtos").forward(request, response);
                return;
            }

            request.setAttribute("produto", produto);
            request.setAttribute("editar", true);
            request.getRequestDispatcher("form-produto.jsp").forward(request, response);
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            request.getRequestDispatcher("lista-produtos").forward(request, response);
        }
    }

    private void atualizarProduto(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = inteiro(request, "id");
        if (id == null) {
            request.setAttribute("erro", "Id inválido");
            request.getRequestDispatcher("lista-produtos").forward(request, response);
            return;
        }

        Produto produto = montarProduto(request, id);
        ProdutoService produtoService = new ProdutoService();
        List<String> erros = produtoService.validar(produto);
        if (!erros.isEmpty()) {
            request.setAttribute("erros", erros);
            request.setAttribute("editar", true);
            request.setAttribute("produto", produto);
            request.getRequestDispatcher("form-produto.jsp").forward(request, response);
            return;
        }

        try {
            produtoService.atualizar(produto);
            response.sendRedirect("lista-produtos");
        } catch (RuntimeException e) {
            if ("Produto não encontrado".equals(e.getMessage())) {
                request.setAttribute("erro", e.getMessage());
                request.getRequestDispatcher("lista-produtos").forward(request, response);
                return;
            }

            request.setAttribute("erro", e.getMessage());
            request.setAttribute("editar", true);
            request.setAttribute("produto", produto);
            request.getRequestDispatcher("form-produto.jsp").forward(request, response);
        }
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
            new ProdutoService().excluir(id);
            response.sendRedirect("lista-produtos");
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            mostrarLista(request, response);
        }
    }

    private void mostrarLista(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("listaProdutos", new ProdutoService().listar());
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
        }

        request.getRequestDispatcher("lista-produtos.jsp").forward(request, response);
    }

    private Produto montarProduto(HttpServletRequest request, int id) {
        return new Produto(
                id,
                texto(request, "codigo"),
                texto(request, "nome"),
                numeroDecimal(texto(request, "valor")),
                numeroDecimal(texto(request, "peso")),
                numeroDecimal(texto(request, "comprimento")),
                numeroDecimal(texto(request, "altura")),
                numeroDecimal(texto(request, "largura"))
        );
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

    private double numeroDecimal(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(valor.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
