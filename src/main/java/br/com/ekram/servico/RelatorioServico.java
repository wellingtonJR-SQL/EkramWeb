package br.com.ekram.servico;

import br.com.ekram.model.Fornecedor;
import br.com.ekram.model.Produto;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Relatório de estoque (RF12): valor por categoria, por fornecedor e por produto. */
public class RelatorioServico {

    /** Valor do filtro de fornecedor que traz só os produtos sem fornecedor. */
    public static final int SEM_FORNECEDOR = 0;

    private final ProdutoServico produtos;
    private final FornecedorServico fornecedores;

    public RelatorioServico(ProdutoServico produtos, FornecedorServico fornecedores) {
        this.produtos = produtos;
        this.fornecedores = fornecedores;
    }

    /** Filtro nulo (ou categoria vazia) significa "todos". */
    public Relatorio gerar(String categoria, Integer idFornecedor) {
        Map<Integer, String> nomes = fornecedores.listarTodos().stream()
                .collect(Collectors.toMap(Fornecedor::getId, RelatorioServico::nomeCurto,
                        (a, b) -> a, LinkedHashMap::new));
        List<Produto> todos = produtos.listarTodos();

        List<Linha> linhas = todos.stream()
                .filter(p -> categoria == null || categoria.isBlank() || categoria.equals(p.getCategoria()))
                .filter(p -> idFornecedor == null || idFornecedor == idOuZero(p))
                .map(p -> new Linha(p.getNome(), p.getCategoria(),
                        nomes.getOrDefault(idOuZero(p), "Sem fornecedor"),
                        p.getQuantidade(), p.getValor(), p.getValorEmEstoque()))
                .sorted(Comparator.comparing(Linha::valorEmEstoque).reversed())
                .toList();

        List<String> categorias = todos.stream()
                .map(Produto::getCategoria)
                .filter(c -> c != null && !c.isBlank())
                .distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList();

        return new Relatorio(categorias, nomes, linhas,
                somarPor(linhas, l -> l.categoria() == null || l.categoria().isBlank()
                        ? "Sem categoria" : l.categoria()),
                somarPor(linhas, Linha::fornecedor));
    }

    /** Soma o valor em estoque de cada grupo, do maior para o menor. */
    private static List<Total> somarPor(List<Linha> linhas, Function<Linha, String> grupo) {
        Map<String, BigDecimal> somas = new LinkedHashMap<>();
        linhas.forEach(l -> somas.merge(grupo.apply(l), l.valorEmEstoque(), BigDecimal::add));
        return somas.entrySet().stream()
                .map(e -> new Total(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(Total::valor).reversed())
                .toList();
    }

    private static int idOuZero(Produto p) {
        return p.possuiFornecedor() ? p.getIdFornecedor() : SEM_FORNECEDOR;
    }

    private static String nomeCurto(Fornecedor f) {
        return f.getNomeFantasia() == null || f.getNomeFantasia().isBlank() ? f.getRazaoSocial() : f.getNomeFantasia();
    }

    public record Linha(String nome, String categoria, String fornecedor, int quantidade,
                        BigDecimal valor, BigDecimal valorEmEstoque) {
    }

    public record Total(String nome, BigDecimal valor) {
    }

    /** As categorias e os fornecedores são as opções dos filtros (sempre completas). */
    public record Relatorio(List<String> categorias, Map<Integer, String> fornecedores, List<Linha> produtos,
                            List<Total> porCategoria, List<Total> porFornecedor) {

        public BigDecimal valorTotal() {
            return produtos.stream().map(Linha::valorEmEstoque).reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        public long unidades() {
            return produtos.stream().mapToLong(Linha::quantidade).sum();
        }
    }
}
