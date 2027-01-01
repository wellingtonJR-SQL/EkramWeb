package br.com.ekram.servico;

import br.com.ekram.excecao.NaoEncontradoException;
import br.com.ekram.excecao.RegraNegocioException;
import java.util.List;
import java.util.Optional;
import br.com.ekram.model.Fornecedor;
import br.com.ekram.repositorio.FornecedorRepositorio;
import br.com.ekram.repositorio.ProdutoRepositorio;
import br.com.ekram.validacao.Validador;

/**
 * Regras de negócio de fornecedores.
 */
public class FornecedorServico {

    private final FornecedorRepositorio repositorio;
    private final ProdutoRepositorio produtoRepositorio;
    private final Validador<Fornecedor> validador;

    public FornecedorServico(FornecedorRepositorio repositorio, ProdutoRepositorio produtoRepositorio,
                             Validador<Fornecedor> validador) {
        this.repositorio = repositorio;
        this.produtoRepositorio = produtoRepositorio;
        this.validador = validador;
    }

    public Fornecedor cadastrar(Fornecedor fornecedor) {
        prepararParaGravar(fornecedor);
        return repositorio.inserir(fornecedor);
    }

    public void atualizar(Fornecedor fornecedor) {
        exigirExistente(fornecedor.getId());
        prepararParaGravar(fornecedor);
        repositorio.atualizar(fornecedor);
    }

    /**
     * Exclui o fornecedor; os produtos dele continuam cadastrados, porém sem fornecedor
     * (mesmo comportamento do ON DELETE SET NULL do banco, agora explícito na regra de negócio).
     */
    public void excluir(int id) {
        exigirExistente(id);
        produtoRepositorio.removerVinculoFornecedor(id);
        repositorio.excluir(id);
    }

    public Optional<Fornecedor> buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    public List<Fornecedor> listarTodos() {
        return repositorio.listarTodos();
    }

    public int contar() {
        return repositorio.contar();
    }

    private void prepararParaGravar(Fornecedor f) {
        f.setRazaoSocial(NormalizadorCadastro.texto(f.getRazaoSocial()));
        f.setNomeFantasia(NormalizadorCadastro.texto(f.getNomeFantasia()));
        f.setCnpj(NormalizadorCadastro.digitos(f.getCnpj()));
        f.setEmail(NormalizadorCadastro.texto(f.getEmail()).toLowerCase());
        f.setTelefone(NormalizadorCadastro.digitos(f.getTelefone()));
        f.setEndereco(NormalizadorCadastro.endereco(f.getEndereco()));
        validador.validar(f);
        garantirCnpjUnico(f);
    }

    private void garantirCnpjUnico(Fornecedor f) {
        repositorio.buscarPorCnpj(f.getCnpj())
                .filter(existente -> existente.getId() != f.getId())
                .ifPresent(existente -> {
                    throw new RegraNegocioException("CNPJ já cadastrado para " + existente.getRazaoSocial() + ".", "cnpj");
                });
    }

    private void exigirExistente(int id) {
        if (repositorio.buscarPorId(id).isEmpty()) {
            throw new NaoEncontradoException("Fornecedor " + id + " não encontrado.");
        }
    }
}
