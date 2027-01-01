package br.com.ekram.servico;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import br.com.ekram.model.Produto;

/**
 * Cálculos e regras de estoque.
 *
 * Etapa 7: o somatório do valor em estoque ficava dentro de PainelServico.resumo(),
 * misturado com a contagem dos cadastros. Ele foi separado neste método próprio,
 * sem acesso a banco de dados, para poder ser testado com JUnit.
 * A regra de reposição de estoque é nova: o painel mostra quantos produtos
 * chegaram ao estoque mínimo e a versão web terá a lista de compras.
 */
public final class CalculadoraEstoque {

    /** Estoque mínimo usado quando nenhum outro valor é informado. */
    public static final int ESTOQUE_MINIMO_PADRAO = 10;

    private CalculadoraEstoque() {
    }

    /** Soma do valor em estoque (quantidade x valor unitário) de todos os produtos. */
    public static BigDecimal valorTotal(Collection<Produto> produtos) {
        if (produtos == null) {
            return BigDecimal.ZERO;
        }
        return produtos.stream()
                .map(Produto::getValorEmEstoque)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Regra de negócio: o produto precisa de reposição quando a quantidade
     * em estoque chega ao estoque mínimo (quantidade menor ou igual ao mínimo).
     */
    public static boolean precisaReposicao(int quantidade, int estoqueMinimo) {
        exigirNaoNegativo(estoqueMinimo, "Estoque mínimo");
        return quantidade <= estoqueMinimo;
    }

    /**
     * Quantidade a comprar para o estoque chegar ao nível desejado.
     * Nunca é negativa: se já houver estoque suficiente, devolve 0.
     */
    public static int quantidadeParaRepor(int quantidade, int estoqueDesejado) {
        exigirNaoNegativo(quantidade, "Quantidade");
        exigirNaoNegativo(estoqueDesejado, "Estoque desejado");
        return Math.max(0, estoqueDesejado - quantidade);
    }

    /** Produtos da lista que precisam de reposição, na mesma ordem recebida. */
    public static List<Produto> produtosParaRepor(Collection<Produto> produtos, int estoqueMinimo) {
        exigirNaoNegativo(estoqueMinimo, "Estoque mínimo");
        if (produtos == null) {
            return List.of();
        }
        return produtos.stream()
                .filter(p -> precisaReposicao(p.getQuantidade(), estoqueMinimo))
                .collect(Collectors.toList());
    }

    private static void exigirNaoNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativo.");
        }
    }
}
