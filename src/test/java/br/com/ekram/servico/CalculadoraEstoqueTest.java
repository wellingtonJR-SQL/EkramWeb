package br.com.ekram.servico;

import static br.com.ekram.apoio.DadosDeTeste.produto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import br.com.ekram.model.Produto;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários de CalculadoraEstoque: valor total do estoque e regra de reposição.
 * Os produtos são criados em memória; nenhum teste acessa o banco de dados.
 */
public class CalculadoraEstoqueTest {

    // ── valorTotal ──────────────────────────────────────────────────────────

    @Test
    public void valorTotalSomaQuantidadeVezesValorDeCadaProduto() {
        List<Produto> produtos = Arrays.asList(
                produto("Parafuso", 100, "2.50"),   // 100 x 2,50 = 250,00
                produto("Porca", 3, "19.90"));       //   3 x 19,90 = 59,70
        assertEquals(new BigDecimal("309.70"), CalculadoraEstoque.valorTotal(produtos));
    }

    @Test
    public void produtoSemEstoqueNaoAlteraOValorTotal() {
        List<Produto> produtos = Arrays.asList(
                produto("Arruela", 0, "1.00"),       //  0 x 1,00 = 0,00
                produto("Prego", 10, "0.15"));       // 10 x 0,15 = 1,50
        assertEquals(new BigDecimal("1.50"), CalculadoraEstoque.valorTotal(produtos));
    }

    @Test
    public void valorTotalDeListaVaziaEZero() {
        assertEquals(BigDecimal.ZERO, CalculadoraEstoque.valorTotal(Collections.emptyList()));
    }

    @Test
    public void valorTotalDeListaNulaEZero() {
        assertEquals(BigDecimal.ZERO, CalculadoraEstoque.valorTotal(null));
    }

    // ── precisaReposicao: valores-limite em torno do estoque mínimo (10) ────

    @Test
    public void precisaReposicaoQuandoQuantidadeEstaAbaixoDoMinimo() {
        assertTrue(CalculadoraEstoque.precisaReposicao(9, 10));
    }

    @Test
    public void precisaReposicaoQuandoQuantidadeEIgualAoMinimo() {
        assertTrue(CalculadoraEstoque.precisaReposicao(10, 10));
    }

    @Test
    public void naoPrecisaReposicaoQuandoQuantidadeEstaAcimaDoMinimo() {
        assertFalse(CalculadoraEstoque.precisaReposicao(11, 10));
    }

    @Test
    public void estoqueZeradoPrecisaReposicao() {
        assertTrue(CalculadoraEstoque.precisaReposicao(0, CalculadoraEstoque.ESTOQUE_MINIMO_PADRAO));
    }

    @Test
    public void estoqueMinimoNegativoNaoEAceito() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> CalculadoraEstoque.precisaReposicao(5, -1));
        assertEquals("Estoque mínimo não pode ser negativo.", erro.getMessage());
    }

    // ── quantidadeParaRepor ─────────────────────────────────────────────────

    @Test
    public void quantidadeParaReporCompletaAteOEstoqueDesejado() {
        assertEquals(46, CalculadoraEstoque.quantidadeParaRepor(4, 50));
    }

    @Test
    public void quantidadeParaReporEZeroQuandoJaHaEstoqueSuficiente() {
        assertEquals(0, CalculadoraEstoque.quantidadeParaRepor(60, 50));
    }

    @Test
    public void quantidadeParaReporNaoAceitaQuantidadeNegativa() {
        assertThrows(IllegalArgumentException.class, () -> CalculadoraEstoque.quantidadeParaRepor(-1, 50));
    }

    // ── produtosParaRepor ───────────────────────────────────────────────────

    @Test
    public void produtosParaReporTrazSoOsQueChegaramAoMinimo() {
        Produto baixo = produto("Cola", 3, "8.00");
        Produto noLimite = produto("Fita", 10, "5.00");
        Produto suficiente = produto("Lixa", 50, "1.20");

        List<Produto> resultado = CalculadoraEstoque.produtosParaRepor(
                Arrays.asList(baixo, noLimite, suficiente), 10);

        assertEquals(Arrays.asList(baixo, noLimite), resultado);
    }

    @Test
    public void produtosParaReporDeListaNulaDevolveListaVazia() {
        assertTrue(CalculadoraEstoque.produtosParaRepor(null, 10).isEmpty());
    }
}
