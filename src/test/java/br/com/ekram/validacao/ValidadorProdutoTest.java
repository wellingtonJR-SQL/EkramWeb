package br.com.ekram.validacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.ekram.excecao.ValidacaoException;
import java.util.List;
import br.com.ekram.model.Produto;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários das regras de validação de produto.
 */
public class ValidadorProdutoTest {

    private final ValidadorProduto validador = new ValidadorProduto();

    /** Produto que passa em todas as regras; cada teste altera só um campo. */
    private Produto.Builder produtoValido() {
        return Produto.builder().nome("Parafuso").quantidade(10).valor("2.50").ncm("73181500")
                .pesoBruto(1.2).pesoLiquido(1.0);
    }

    private List<String> errosDe(Produto produto) {
        ValidacaoException e = assertThrows(ValidacaoException.class, () -> validador.validar(produto));
        return e.getErros();
    }

    @Test
    public void produtoValidoNaoGeraErros() {
        validador.validar(produtoValido().build()); // não pode lançar exceção
    }

    @Test
    public void nomeEObrigatorio() {
        assertEquals(List.of("Nome do produto é obrigatório."), errosDe(produtoValido().nome("  ").build()));
    }

    @Test
    public void quantidadeNaoPodeSerNegativa() {
        assertEquals(List.of("Quantidade não pode ser negativa."), errosDe(produtoValido().quantidade(-1).build()));
    }

    @Test
    public void valorNaoPodeSerNegativo() {
        assertEquals(List.of("Valor não pode ser negativo."), errosDe(produtoValido().valor("-0.01").build()));
    }

    @Test
    public void pesoLiquidoNaoPodeSerMaiorQueOBruto() {
        assertEquals(List.of("Peso líquido não pode ser maior que o peso bruto."),
                errosDe(produtoValido().pesoBruto(1.0).pesoLiquido(2.0).build()));
    }

    @Test
    public void ncmPrecisaTerOitoDigitos() {
        assertEquals(List.of("NCM deve ter 8 dígitos."), errosDe(produtoValido().ncm("7318150").build()));
    }

    @Test
    public void acumulaTodosOsErrosEncontrados() {
        Produto invalido = Produto.builder().nome("").quantidade(-5).valor("-1").build();
        assertEquals(3, errosDe(invalido).size());
    }
}
