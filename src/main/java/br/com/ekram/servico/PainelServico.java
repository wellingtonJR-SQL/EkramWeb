package br.com.ekram.servico;

import java.math.BigDecimal;
import java.util.List;
import br.com.ekram.model.Produto;

/**
 * Dados do painel inicial (dashboard). No desktop, os contadores eram calculados
 * por Principal.atualizarContadores() a partir das listas estáticas da tela.
 *
 * Etapa 7: os cálculos de estoque passaram para CalculadoraEstoque; esta classe
 * só reúne os números que o painel exibe.
 */
public class PainelServico {

    private final ClienteServico clientes;
    private final FornecedorServico fornecedores;
    private final ProdutoServico produtos;

    public PainelServico(ClienteServico clientes, FornecedorServico fornecedores, ProdutoServico produtos) {
        this.clientes = clientes;
        this.fornecedores = fornecedores;
        this.produtos = produtos;
    }

    public Resumo resumo() {
        List<Produto> lista = produtos.listarTodos();
        return new Resumo(clientes.contar(), fornecedores.contar(), produtos.contar(),
                CalculadoraEstoque.valorTotal(lista),
                CalculadoraEstoque.produtosParaRepor(lista, CalculadoraEstoque.ESTOQUE_MINIMO_PADRAO).size());
    }

    /** Totais exibidos no painel. */
    public record Resumo(int clientes, int fornecedores, int produtos, BigDecimal valorEstoque,
                         int produtosParaRepor) {
    }
}
