package service;

import dao.EntregaDAO;
import db.ConnectionFactory;
import model.Cliente;
import model.Entrega;
import model.ItemEntrega;
import model.Produto;
import model.StatusEntrega;
import validation.ValidadorEntrega;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EntregaService {

    private ClienteService clienteService = new ClienteService();
    private ProdutoService produtoService = new ProdutoService();

    public List<String> validarItem(String codigo, Integer quantidade) {
        List<String> erros = new ArrayList<>();
        if (codigo == null || codigo.isEmpty()) {
            erros.add("codigo do produto inválido");
        }
        if (quantidade == null || quantidade <= 0) {
            erros.add("Quantidade inválida");
        }
        return erros;
    }

    public void recusarProdutoRepetido(List<ItemEntrega> itens, String codigo) {
        for (ItemEntrega itemNaLista : itens) {
            if (itemNaLista.getProduto().getCodigo().equals(codigo)) {
                throw new RuntimeException("Esse produto já está na entrega");
            }
        }
    }

    public Produto buscarProduto(String codigo) {
        Produto produto = produtoService.buscarPorCodigo(codigo);
        if (produto == null) {
            throw new RuntimeException("Produto não encontrado. Cadastre o produto antes.");
        }
        return produto;
    }

    public List<ItemEntrega> removerItem(List<ItemEntrega> itens, Integer idProduto) {
        List<ItemEntrega> novaLista = new ArrayList<>();
        for (ItemEntrega item : itens) {
            if (idProduto == null || item.getProduto().getId() != idProduto) {
                novaLista.add(item);
            }
        }
        return novaLista;
    }

    public List<String> salvar(String documentoRemetente, String documentoDestinatario, List<ItemEntrega> itens, Integer idEdicao) {
        Cliente remetente = clienteService.buscarPorDocumento(documentoRemetente);
        Cliente destinatario = clienteService.buscarPorDocumento(documentoDestinatario);

        if (remetente == null) {
            throw new RuntimeException("Remetente não encontrado. Cadastre o cliente antes.");
        }
        if (destinatario == null) {
            throw new RuntimeException("Destinatário não encontrado. Cadastre o cliente antes.");
        }

        Entrega entrega = new Entrega(
                idEdicao == null ? 0 : idEdicao,
                remetente,
                destinatario,
                remetente.getEndereco(),
                destinatario.getEndereco(),
                itens,
                StatusEntrega.PENDENTE
        );

        ValidadorEntrega validadorEntrega = new ValidadorEntrega();
        List<String> erros = validadorEntrega.validar(entrega);
        if (!erros.isEmpty()) {
            return erros;
        }

        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            EntregaDAO entregaDAO = new EntregaDAO(connection);
            if (idEdicao == null) {
                entregaDAO.salvar(entrega);
                return erros;
            }

            Entrega antiga = entregaDAO.buscarPorId(idEdicao);
            if (antiga == null) {
                throw new RuntimeException("Entrega não encontrada");
            }
            if (antiga.getStatus() != StatusEntrega.PENDENTE) {
                throw new RuntimeException("Só é possível editar entrega pendente");
            }
            entregaDAO.atualizarEntrega(entrega);
            return erros;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao gravar entrega: " + mensagemBanco(e));
        } catch (RuntimeException e) {
            if ("Entrega não encontrada".equals(e.getMessage())
                    || "Só é possível editar entrega pendente".equals(e.getMessage())) {
                throw e;
            }
            throw new RuntimeException("Erro ao gravar entrega: " + mensagemBanco(e));
        }
    }

    public Entrega buscarParaEditar(int id) {
        Entrega entrega;
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            entrega = new EntregaDAO(connection).buscarPorId(id);
        } catch (SQLException | RuntimeException e) {
            throw new RuntimeException("Erro ao buscar entrega: " + mensagemBanco(e));
        }

        if (entrega == null) {
            throw new RuntimeException("Entrega não encontrada");
        }
        if (entrega.getStatus() != StatusEntrega.PENDENTE) {
            throw new RuntimeException("Só é possível editar entrega pendente");
        }
        return entrega;
    }

    public List<Entrega> listar() {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            return new EntregaDAO(connection).listarTodas();
        } catch (SQLException | RuntimeException e) {
            throw new RuntimeException("Erro ao listar entregas: " + mensagemBanco(e));
        }
    }

    public void excluir(int id) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            EntregaDAO entregaDAO = new EntregaDAO(connection);
            Entrega entrega = entregaDAO.buscarPorId(id);
            if (entrega == null) {
                throw new RuntimeException("Entrega não encontrada");
            }
            if (entrega.getStatus() != StatusEntrega.ENTREGUE
                    && entrega.getStatus() != StatusEntrega.CANCELADA) {
                throw new RuntimeException("Só é possível excluir entrega concluída ou cancelada");
            }
            entregaDAO.excluir(entrega.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir entrega: " + mensagemBanco(e));
        } catch (RuntimeException e) {
            if ("Entrega não encontrada".equals(e.getMessage())
                    || "Só é possível excluir entrega concluída ou cancelada".equals(e.getMessage())) {
                throw e;
            }
            throw new RuntimeException("Erro ao excluir entrega: " + mensagemBanco(e));
        }
    }

    public void atualizarStatus(int id, String acao) {
        try (Connection connection = new ConnectionFactory().recuperarConexao()) {
            EntregaDAO entregaDAO = new EntregaDAO(connection);
            Entrega entrega = entregaDAO.buscarPorId(id);
            if (entrega == null) {
                throw new RuntimeException("Entrega não encontrada");
            }

            if ("iniciar".equals(acao)) {
                if (entrega.getStatus() != StatusEntrega.PENDENTE) {
                    throw new RuntimeException("Só é possível iniciar entrega pendente");
                }
                entrega.setStatus(StatusEntrega.EM_ANDAMENTO);
                entregaDAO.atualizar(entrega);
            } else if ("concluir".equals(acao)) {
                if (entrega.getStatus() != StatusEntrega.EM_ANDAMENTO) {
                    throw new RuntimeException("Só é possível concluir entrega em andamento");
                }
                entrega.setStatus(StatusEntrega.ENTREGUE);
                entregaDAO.atualizar(entrega);
            } else if ("cancelar".equals(acao)) {
                if (entrega.getStatus() == StatusEntrega.ENTREGUE) {
                    throw new RuntimeException("Não é possível cancelar uma entrega já concluída");
                }
                if (entrega.getStatus() == StatusEntrega.CANCELADA) {
                    throw new RuntimeException("Entrega já está cancelada");
                }
                entrega.setStatus(StatusEntrega.CANCELADA);
                entregaDAO.atualizar(entrega);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar status: " + mensagemBanco(e));
        } catch (RuntimeException e) {
            if (e.getMessage() != null && !e.getMessage().startsWith("Erro ao")) {
                throw e;
            }
            throw new RuntimeException("Erro ao atualizar status: " + mensagemBanco(e));
        }
    }

    private String mensagemBanco(Exception e) {
        Throwable causa = e.getCause();
        String texto = e.getMessage();
        if (causa != null) {
            texto = causa.getMessage();
        }
        return texto != null ? texto : e.getMessage();
    }
}
