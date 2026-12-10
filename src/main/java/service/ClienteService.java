package service;

import dao.ClienteDAO;
import db.ConnectionFactory;
import model.Cliente;
import model.Endereco;
import validation.ValidadorCliente;
import validation.ValidadorEndereco;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteService {

    public List<String> validar(Cliente cliente) {
        ValidadorCliente validadorCliente = new ValidadorCliente();
        ValidadorEndereco validadorEndereco = new ValidadorEndereco();
        List<String> erros = new ArrayList<>();
        erros.addAll(validadorCliente.validar(cliente));
        erros.addAll(validadorEndereco.validar(cliente.getEndereco()));
        return erros;
    }

    public void salvar(Cliente cliente) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            new ClienteDAO(connection).salvar(cliente);
        } catch (SQLException | RuntimeException e) {
            throw new RuntimeException("Erro ao gravar cliente: " + mensagemBanco(e));
        }
    }

    public Cliente buscarPorDocumento(String documento) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            return new ClienteDAO(connection).buscarPorDocumento(documento);
        } catch (SQLException | RuntimeException e) {
            throw new RuntimeException("Erro ao buscar cliente: " + mensagemBanco(e));
        }
    }

    public void atualizar(String documentoAtual, Cliente cliente) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            ClienteDAO clienteDAO = new ClienteDAO(connection);
            Cliente gravado = clienteDAO.buscarPorDocumento(documentoAtual);
            if (gravado == null) {
                throw new RuntimeException("Cliente não encontrado");
            }

            Endereco endereco = cliente.getEndereco();
            Endereco enderecoGravado = gravado.getEndereco();
            if (endereco.getId() > 0 && (enderecoGravado == null || enderecoGravado.getId() != endereco.getId())) {
                throw new RuntimeException("Endereço não encontrado para este cliente");
            }

            clienteDAO.atualizar(documentoAtual, cliente);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar cliente: " + mensagemBanco(e));
        } catch (RuntimeException e) {
            if ("Cliente não encontrado".equals(e.getMessage())
                    || "Endereço não encontrado para este cliente".equals(e.getMessage())) {
                throw e;
            }
            throw new RuntimeException("Erro ao atualizar cliente: " + mensagemBanco(e));
        }
    }

    public List<Cliente> listar() {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            return new ClienteDAO(connection).listarTodas();
        } catch (SQLException | RuntimeException e) {
            throw new RuntimeException("Erro ao listar clientes: " + mensagemBanco(e));
        }
    }

    public void excluir(String documento) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            ClienteDAO clienteDAO = new ClienteDAO(connection);
            Cliente existente = clienteDAO.buscarPorDocumento(documento);
            if (existente == null) {
                throw new RuntimeException("Cliente não encontrado");
            }
            clienteDAO.deletar(documento);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir cliente: " + mensagemBanco(e));
        } catch (RuntimeException e) {
            if ("Cliente não encontrado".equals(e.getMessage())) {
                throw e;
            }
            throw new RuntimeException("Erro ao excluir cliente: " + mensagemBanco(e));
        }
    }

    private String mensagemBanco(Exception e) {
        Throwable causa = e.getCause();
        String texto = e.getMessage();
        if (causa != null) {
            texto = causa.getMessage();
        }
        if (texto != null && texto.contains("duplicate")) {
            return "já existe um cliente com esse CPF/CNPJ";
        }
        if (texto != null && texto.toLowerCase().contains("foreign")) {
            return "não é possível excluir: cliente vinculado a uma entrega";
        }
        return texto != null ? texto : e.getMessage();
    }
}
