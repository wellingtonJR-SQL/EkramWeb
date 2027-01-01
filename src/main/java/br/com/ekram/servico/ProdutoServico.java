package br.com.ekram.servico;

import br.com.ekram.excecao.NaoEncontradoException;
import br.com.ekram.excecao.RegraNegocioException;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import br.com.ekram.model.Produto;
import br.com.ekram.repositorio.FornecedorRepositorio;
import br.com.ekram.repositorio.ProdutoRepositorio;
import br.com.ekram.validacao.Validador;

/**
 * Regras de negócio de produtos.
 */
public class ProdutoServico {

    private final ProdutoRepositorio repositorio;
    private final FornecedorRepositorio fornecedorRepositorio;
    private final Validador<Produto> validador;

    public ProdutoServico(ProdutoRepositorio repositorio, FornecedorRepositorio fornecedorRepositorio,
                          Validador<Produto> validador) {
        this.repositorio = repositorio;
        this.fornecedorRepositorio = fornecedorRepositorio;
        this.validador = validador;
    }

    public Produto cadastrar(Produto produto) {
        prepararParaGravar(produto);
        return repositorio.inserir(produto);
    }

    public void atualizar(Produto produto) {
        exigirExistente(produto.getId());
        prepararParaGravar(produto);
        repositorio.atualizar(produto);
    }

    public void excluir(int id) {
        exigirExistente(id);
        repositorio.excluir(id);
    }

    public Optional<Produto> buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    public List<Produto> listarTodos() {
        return repositorio.listarTodos();
    }

    public List<Produto> listarPorFornecedor(int idFornecedor) {
        return repositorio.listarPorFornecedor(idFornecedor);
    }

    /** Produtos que chegaram ao estoque mínimo informado (regra em CalculadoraEstoque). */
    public List<Produto> listarParaReposicao(int estoqueMinimo) {
        return CalculadoraEstoque.produtosParaRepor(repositorio.listarTodos(), estoqueMinimo);
    }

    public int contar() {
        return repositorio.contar();
    }

    private void prepararParaGravar(Produto p) {
        p.setNome(NormalizadorCadastro.texto(p.getNome()));
        p.setFabricante(NormalizadorCadastro.texto(p.getFabricante()));
        p.setDescricao(NormalizadorCadastro.texto(p.getDescricao()));
        p.setCategoria(NormalizadorCadastro.texto(p.getCategoria()));
        p.setNcm(NormalizadorCadastro.digitos(p.getNcm()));
        p.setObservacoes(NormalizadorCadastro.texto(p.getObservacoes()));
        if (p.getIdFornecedor() != null && p.getIdFornecedor() <= 0) {
            p.setIdFornecedor(null);
        }
        p.setValor(p.getValor().setScale(2, RoundingMode.HALF_UP)); // como o banco grava
        validador.validar(p);
        if (p.possuiFornecedor() && fornecedorRepositorio.buscarPorId(p.getIdFornecedor()).isEmpty()) {
            throw new RegraNegocioException("Fornecedor " + p.getIdFornecedor() + " não existe.");
        }
    }

    private void exigirExistente(int id) {
        if (repositorio.buscarPorId(id).isEmpty()) {
            throw new NaoEncontradoException("Produto " + id + " não encontrado.");
        }
    }
}
