package servlet;

import model.Cliente;
import model.Endereco;
import service.ClienteService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet({"/lancar-cliente", "/lista-clientes"})
public class ClienteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        request.setAttribute("menuAtivo", "clientes");

        if ("/lista-clientes".equals(request.getServletPath())) {
            mostrarLista(request, response);
            return;
        }

        if ("editar".equals(request.getParameter("acao"))) {
            editar(request, response);
            return;
        }

        request.getRequestDispatcher("form-cliente.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        request.setAttribute("menuAtivo", "clientes");

        if ("/lista-clientes".equals(request.getServletPath())) {
            if ("excluir".equals(request.getParameter("acao"))) {
                excluir(request, response);
                return;
            }
            mostrarLista(request, response);
            return;
        }

        if ("salvarAlteracao".equals(request.getParameter("acao"))) {
            salvarAlteracao(request, response);
            return;
        }

        cadastrarCliente(request, response);
    }

    private void cadastrarCliente(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Cliente cliente = montarCliente(request);
        ClienteService clienteService = new ClienteService();
        List<String> erros = clienteService.validar(cliente);
        if (!erros.isEmpty()) {
            request.setAttribute("erros", erros);
            request.setAttribute("cliente", cliente);
            request.getRequestDispatcher("form-cliente.jsp").forward(request, response);
            return;
        }

        try {
            clienteService.salvar(cliente);
            response.sendRedirect("lista-clientes");
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            request.setAttribute("cliente", cliente);
            request.getRequestDispatcher("form-cliente.jsp").forward(request, response);
        }
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String documento = request.getParameter("documento");

        try {
            Cliente cliente = new ClienteService().buscarPorDocumento(documento);
            if (cliente == null) {
                request.setAttribute("erro", "Cliente não encontrado");
                request.getRequestDispatcher("lista-clientes").forward(request, response);
                return;
            }

            request.setAttribute("cliente", cliente);
            request.setAttribute("editar", true);
            request.setAttribute("documentoAtual", cliente.getDocumento());
            request.getRequestDispatcher("form-cliente.jsp").forward(request, response);
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            request.getRequestDispatcher("lista-clientes").forward(request, response);
        }
    }

    private void salvarAlteracao(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String documentoAtual = request.getParameter("documentoAtual");
        Cliente cliente = montarCliente(request);
        ClienteService clienteService = new ClienteService();
        List<String> erros = clienteService.validar(cliente);
        if (!erros.isEmpty()) {
            request.setAttribute("erros", erros);
            request.setAttribute("editar", true);
            request.setAttribute("cliente", cliente);
            request.setAttribute("documentoAtual", documentoAtual);
            request.getRequestDispatcher("form-cliente.jsp").forward(request, response);
            return;
        }

        try {
            clienteService.atualizar(documentoAtual, cliente);
            response.sendRedirect("lista-clientes");
        } catch (RuntimeException e) {
            if ("Cliente não encontrado".equals(e.getMessage())) {
                request.setAttribute("erro", e.getMessage());
                request.getRequestDispatcher("lista-clientes").forward(request, response);
                return;
            }

            request.setAttribute("erro", e.getMessage());
            request.setAttribute("editar", true);
            request.setAttribute("cliente", cliente);
            request.setAttribute("documentoAtual", documentoAtual);
            request.getRequestDispatcher("form-cliente.jsp").forward(request, response);
        }
    }

    private void excluir(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String documento = request.getParameter("documento");

        try {
            new ClienteService().excluir(documento);
            response.sendRedirect("lista-clientes");
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
            mostrarLista(request, response);
        }
    }

    private void mostrarLista(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("listaClientes", new ClienteService().listar());
        } catch (RuntimeException e) {
            request.setAttribute("erro", e.getMessage());
        }

        request.getRequestDispatcher("lista-clientes.jsp").forward(request, response);
    }

    private Cliente montarCliente(HttpServletRequest request) {
        Integer idEndereco = inteiro(request.getParameter("enderecoId"));
        Endereco endereco = new Endereco(
                idEndereco == null ? 0 : idEndereco,
                texto(request, "cep"),
                texto(request, "rua"),
                texto(request, "numero"),
                texto(request, "bairro"),
                texto(request, "cidade"),
                texto(request, "estado")
        );
        return new Cliente(
                texto(request, "telefone"),
                texto(request, "documento"),
                texto(request, "nome"),
                endereco
        );
    }

    private String texto(HttpServletRequest request, String nome) {
        String valor = request.getParameter(nome);
        if (valor == null) {
            return "";
        }
        return valor.trim();
    }

    private Integer inteiro(String valor) {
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
