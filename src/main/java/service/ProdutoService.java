package service;

import dao.ProdutoDAO;
import db.ConnectionFactory;
import model.Produto;
import validation.ValidadorProduto;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ProdutoService {

    public List<String> validar(Produto produto) {
        ValidadorProduto validadorProduto = new ValidadorProduto();
        return validadorProduto.validar(produto);
    }

    public void salvar(Produto produto) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            new ProdutoDAO(connection).salvar(produto);
        } catch (SQLException | RuntimeException e) {
            throw new RuntimeException("Erro ao gravar produto: " + mensagemBanco(e));
        }
    }

    public Produto buscarPorId(int id) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            return new ProdutoDAO(connection).buscarPorId(id);
        } catch (SQLException | RuntimeException e) {
            throw new RuntimeException("Erro ao buscar produto: " + mensagemBanco(e));
        }
    }

    public Produto buscarPorCodigo(String codigo) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            return new ProdutoDAO(connection).buscarPorCodigo(codigo);
        } catch (SQLException | RuntimeException e) {
            throw new RuntimeException("Erro ao buscar produto: " + mensagemBanco(e));
        }
    }

    public void atualizar(Produto produto) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            ProdutoDAO produtoDAO = new ProdutoDAO(connection);
            if (produtoDAO.buscarPorId(produto.getId()) == null) {
                throw new RuntimeException("Produto não encontrado");
            }
            produtoDAO.atualizar(produto);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar produto: " + mensagemBanco(e));
        } catch (RuntimeException e) {
            if ("Produto não encontrado".equals(e.getMessage())) {
                throw e;
            }
            throw new RuntimeException("Erro ao atualizar produto: " + mensagemBanco(e));
        }
    }

    public List<Produto> listar() {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            return new ProdutoDAO(connection).listarTodas();
        } catch (SQLException | RuntimeException e) {
            throw new RuntimeException("Erro ao listar produtos: " + mensagemBanco(e));
        }
    }

    public void excluir(int id) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            ProdutoDAO produtoDAO = new ProdutoDAO(connection);
            Produto existente = produtoDAO.buscarPorId(id);
            if (existente == null) {
                throw new RuntimeException("Produto não encontrado");
            }
            produtoDAO.deletar(id);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir produto: " + mensagemBanco(e));
        } catch (RuntimeException e) {
            if ("Produto não encontrado".equals(e.getMessage())) {
                throw e;
            }
            throw new RuntimeException("Erro ao excluir produto: " + mensagemBanco(e));
        }
    }

    private String mensagemBanco(Exception e) {
        Throwable causa = e.getCause();
        String texto = e.getMessage();
        if (causa != null) {
            texto = causa.getMessage();
        }
        if (texto != null && texto.toLowerCase().contains("foreign")) {
            return "não é possível excluir: produto vinculado a uma entrega";
        }
        return texto != null ? texto : e.getMessage();
    }
}
