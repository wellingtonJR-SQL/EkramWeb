package br.com.ekram.servico;

import static br.com.ekram.apoio.DadosDeTeste.produto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.ekram.excecao.RegraNegocioException;
import java.util.List;
import java.util.stream.Collectors;
import br.com.ekram.model.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes das regras de negócio de produtos, incluindo a lista de reposição (repositórios em memória).
 */
public class ProdutoServicoTest {

    private ProdutoServico servico;

    @BeforeEach
    public void criarServicoEmMemoria() {
        servico = FabricaServicos.emMemoria().produtos();
    }

    @Test
    public void cadastroNormalizaNomeENcm() {
        Produto p = servico.cadastrar(Produto.builder().nome("  Parafuso ").ncm("7318.15.00").quantidade(1).build());

        assertEquals("Parafuso", p.getNome());
        assertEquals("73181500", p.getNcm());
    }

    @Test
    public void fornecedorZeroSignificaProdutoSemFornecedor() {
        Produto p = servico.cadastrar(Produto.builder().nome("Parafuso").idFornecedor(0).build());
        assertNull(p.getIdFornecedor());
    }

    @Test
    public void naoAceitaFornecedorInexistente() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.cadastrar(Produto.builder().nome("Parafuso").idFornecedor(999).build()));
        assertEquals("Fornecedor 999 não existe.", erro.getMessage());
    }

    @Test
    public void listaProdutosQuePrecisamDeReposicao() {
        servico.cadastrar(produto("Lixa", 50, "1.20"));
        servico.cadastrar(produto("Cola", 3, "8.00"));
        servico.cadastrar(produto("Fita", 10, "5.00"));

        List<String> nomes = servico.listarParaReposicao(10).stream()
                .map(Produto::getNome).collect(Collectors.toList());

        assertEquals(List.of("Cola", "Fita"), nomes);
    }

    @Test
    public void listaDeReposicaoNaoAceitaEstoqueMinimoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> servico.listarParaReposicao(-1));
    }
}
