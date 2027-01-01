package br.com.ekram.servico;

import br.com.ekram.excecao.NaoEncontradoException;
import br.com.ekram.excecao.RegraNegocioException;
import java.util.List;
import java.util.Optional;
import br.com.ekram.model.Cliente;
import br.com.ekram.repositorio.ClienteRepositorio;
import br.com.ekram.validacao.Validador;

/**
 * Regras de negócio de clientes. Não conhece Swing, HTML nem SQL:
 * recebe suas dependências pelo construtor (injeção de dependência).
 */
public class ClienteServico {

    private final ClienteRepositorio repositorio;
    private final Validador<Cliente> validador;

    public ClienteServico(ClienteRepositorio repositorio, Validador<Cliente> validador) {
        this.repositorio = repositorio;
        this.validador = validador;
    }

    public Cliente cadastrar(Cliente cliente) {
        prepararParaGravar(cliente);
        return repositorio.inserir(cliente);
    }

    public void atualizar(Cliente cliente) {
        exigirExistente(cliente.getId());
        prepararParaGravar(cliente);
        repositorio.atualizar(cliente);
    }

    public void excluir(int id) {
        exigirExistente(id);
        repositorio.excluir(id);
    }

    public Optional<Cliente> buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    public List<Cliente> listarTodos() {
        return repositorio.listarTodos();
    }

    public int contar() {
        return repositorio.contar();
    }

    private void prepararParaGravar(Cliente c) {
        c.setNome(NormalizadorCadastro.texto(c.getNome()));
        c.setCpf(NormalizadorCadastro.digitos(c.getCpf()));
        c.setRg(NormalizadorCadastro.texto(c.getRg()));
        c.setEmail(NormalizadorCadastro.texto(c.getEmail()).toLowerCase());
        c.setTelefone(NormalizadorCadastro.digitos(c.getTelefone()));
        c.setEndereco(NormalizadorCadastro.endereco(c.getEndereco()));
        validador.validar(c);
        garantirCpfUnico(c);
    }

    private void garantirCpfUnico(Cliente c) {
        repositorio.buscarPorCpf(c.getCpf())
                .filter(existente -> existente.getId() != c.getId())
                .ifPresent(existente -> {
                    throw new RegraNegocioException("CPF já cadastrado para o cliente " + existente.getNome() + ".", "cpf");
                });
    }

    private void exigirExistente(int id) {
        if (repositorio.buscarPorId(id).isEmpty()) {
            throw new NaoEncontradoException("Cliente " + id + " não encontrado.");
        }
    }
}
