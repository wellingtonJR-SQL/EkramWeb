package br.com.ekram.servico;

import br.com.ekram.excecao.ValidacaoException;
import br.com.ekram.model.Fornecedor;
import br.com.ekram.model.Produto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Lista de compras (RF08): produtos que chegaram ao estoque mínimo, agrupados por
 * fornecedor. Os cálculos são os de CalculadoraEstoque, criada na Etapa 7.
 */
public class ReposicaoServico {

    private final ProdutoServico produtos;
    private final FornecedorServico fornecedores;

    public ReposicaoServico(ProdutoServico produtos, FornecedorServico fornecedores) {
        this.produtos = produtos;
        this.fornecedores = fornecedores;
    }

    /** Um grupo por fornecedor; os produtos sem fornecedor ficam no último grupo. */
    public Lista montar(int estoqueMinimo, int estoqueDesejado) {
        if (estoqueMinimo < 0) {
            throw new ValidacaoException(List.of("Estoque mínimo não pode ser negativo."));
        }
        if (estoqueDesejado <= estoqueMinimo) {
            throw new ValidacaoException(List.of("O estoque desejado deve ser maior que o mínimo."));
        }

        List<Produto> paraRepor = produtos.listarParaReposicao(estoqueMinimo);
        List<Fornecedor> ordem = new ArrayList<>(fornecedores.listarTodos());
        ordem.add(null);

        List<Grupo> grupos = new ArrayList<>();
        for (Fornecedor fornecedor : ordem) {
            List<Item> itens = paraRepor.stream()
                    .filter(p -> pertence(p, fornecedor))
                    .map(p -> criarItem(p, estoqueDesejado))
                    .toList();
            if (!itens.isEmpty()) {
                grupos.add(new Grupo(fornecedor, itens));
            }
        }
        return new Lista(estoqueMinimo, estoqueDesejado, grupos);
    }

    private static boolean pertence(Produto produto, Fornecedor fornecedor) {
        return fornecedor == null
                ? !produto.possuiFornecedor()
                : produto.possuiFornecedor() && produto.getIdFornecedor() == fornecedor.getId();
    }

    private static Item criarItem(Produto produto, int estoqueDesejado) {
        int comprar = CalculadoraEstoque.quantidadeParaRepor(produto.getQuantidade(), estoqueDesejado);
        return new Item(produto, comprar, produto.getValor().multiply(BigDecimal.valueOf(comprar)));
    }

    public record Item(Produto produto, int comprar, BigDecimal custo) {
    }

    public record Grupo(Fornecedor fornecedor, List<Item> itens) {

        public BigDecimal total() {
            return itens.stream().map(Item::custo).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    public record Lista(int estoqueMinimo, int estoqueDesejado, List<Grupo> grupos) {

        public int quantidadeProdutos() {
            return grupos.stream().mapToInt(g -> g.itens().size()).sum();
        }

        public BigDecimal custoTotal() {
            return grupos.stream().map(Grupo::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }
}
