package br.com.ekram.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.ekram.excecao.ValidacaoException;
import br.com.ekram.model.Produto;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Lista de compras (RF08) e relatório de estoque (RF12). */
class ReposicaoRelatorioTest {

    private ReposicaoServico reposicao;
    private RelatorioServico relatorio;

    @BeforeEach
    void preparar() {
        FabricaServicos fabrica = FabricaServicos.emMemoria();
        for (int[] estoqueEValor : new int[][]{{3, 10}, {10, 2}, {11, 100}}) {
            fabrica.produtos().cadastrar(Produto.builder().nome("Produto " + estoqueEValor[0])
                    .quantidade(estoqueEValor[0]).valor(String.valueOf(estoqueEValor[1])).build());
        }
        reposicao = new ReposicaoServico(fabrica.produtos(), fabrica.fornecedores());
        relatorio = new RelatorioServico(fabrica.produtos(), fabrica.fornecedores());
    }

    @Test
    void listaSoOsProdutosNoEstoqueMinimo() {
        ReposicaoServico.Lista lista = reposicao.montar(10, 50);
        assertEquals(2, lista.quantidadeProdutos());
        // (50 - 3) x 10 + (50 - 10) x 2
        assertEquals(0, new BigDecimal("550").compareTo(lista.custoTotal()));
    }

    @Test
    void desejadoPrecisaSerMaiorQueOMinimo() {
        assertThrows(ValidacaoException.class, () -> reposicao.montar(10, 10));
        assertThrows(ValidacaoException.class, () -> reposicao.montar(-1, 10));
    }

    @Test
    void relatorioSomaOValorEmEstoque() {
        RelatorioServico.Relatorio r = relatorio.gerar(null, null);
        assertEquals(0, new BigDecimal("1150").compareTo(r.valorTotal()));
        assertEquals(24, r.unidades());
        assertEquals("Produto 11", r.produtos().get(0).nome());
    }
}
