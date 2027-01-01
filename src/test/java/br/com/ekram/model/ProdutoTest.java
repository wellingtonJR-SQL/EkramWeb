package br.com.ekram.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários da entidade Produto: cálculo do valor em estoque,
 * vínculo com fornecedor e padrão Builder.
 */
public class ProdutoTest {

    @Test
    public void valorEmEstoqueEQuantidadeVezesValorUnitario() {
        Produto p = Produto.builder().nome("Parafuso").quantidade(100).valor("2.50").build();
        assertEquals(new BigDecimal("250.00"), p.getValorEmEstoque());
    }

    @Test
    public void valorEmEstoqueComQuantidadeZeroEZero() {
        Produto p = Produto.builder().nome("Martelo").quantidade(0).valor("99.90").build();
        assertEquals(new BigDecimal("0.00"), p.getValorEmEstoque());
    }

    @Test
    public void valorNuloViraZero() {
        Produto p = new Produto();
        p.setQuantidade(5);
        p.setValor(null);
        assertEquals(BigDecimal.ZERO, p.getValor());
        assertEquals(BigDecimal.ZERO, p.getValorEmEstoque());
    }

    @Test
    public void produtoSemFornecedorQuandoIdNuloOuZero() {
        assertFalse(Produto.builder().idFornecedor(null).build().possuiFornecedor());
        assertFalse(Produto.builder().idFornecedor(0).build().possuiFornecedor());
    }

    @Test
    public void produtoComFornecedorQuandoIdPositivo() {
        assertTrue(Produto.builder().idFornecedor(7).build().possuiFornecedor());
    }

    @Test
    public void builderPreencheOsCamposInformados() {
        Produto p = Produto.builder().nome("Parafuso").fabricante("Aço Forte").categoria("Fixação")
                .ncm("73181500").quantidade(100).valor("2.50").pesoBruto(1.2).pesoLiquido(1.0).build();

        assertEquals("Parafuso", p.getNome());
        assertEquals("Aço Forte", p.getFabricante());
        assertEquals("73181500", p.getNcm());
        assertEquals(100, p.getQuantidade());
        assertEquals(1.2, p.getPesoBruto(), 0.0001);
        assertNull(p.getIdFornecedor());
        assertTrue(p.isNova(), "produto ainda não gravado deve ser novo");
    }
}
