package br.com.ekram.servico;

import static br.com.ekram.apoio.DadosDeTeste.CNPJ_VALIDO;
import static br.com.ekram.apoio.DadosDeTeste.CPF_VALIDO;
import static br.com.ekram.apoio.DadosDeTeste.cliente;
import static br.com.ekram.apoio.DadosDeTeste.fornecedor;
import static br.com.ekram.apoio.DadosDeTeste.produto;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes do painel inicial (dashboard): contadores, valor do estoque e
 * quantidade de produtos com estoque baixo (repositórios em memória).
 */
public class PainelServicoTest {

    private FabricaServicos servicos;

    @BeforeEach
    public void criarServicosEmMemoria() {
        servicos = FabricaServicos.emMemoria();
    }

    @Test
    public void painelSemCadastrosComecaZerado() {
        PainelServico.Resumo r = servicos.painel().resumo();

        assertEquals(0, r.clientes());
        assertEquals(0, r.fornecedores());
        assertEquals(0, r.produtos());
        assertEquals(BigDecimal.ZERO, r.valorEstoque());
        assertEquals(0, r.produtosParaRepor());
    }

    @Test
    public void painelContaCadastrosSomaEstoqueEMostraReposicao() {
        servicos.clientes().cadastrar(cliente("Maria", CPF_VALIDO));
        servicos.fornecedores().cadastrar(fornecedor("Fornecedor Teste LTDA", CNPJ_VALIDO));
        servicos.produtos().cadastrar(produto("Parafuso", 100, "2.50"));  // 250,00 - estoque suficiente
        servicos.produtos().cadastrar(produto("Porca", 3, "19.90"));      //  59,70 - precisa repor

        PainelServico.Resumo r = servicos.painel().resumo();

        assertEquals(1, r.clientes());
        assertEquals(1, r.fornecedores());
        assertEquals(2, r.produtos());
        assertEquals(new BigDecimal("309.70"), r.valorEstoque());
        assertEquals(1, r.produtosParaRepor());
    }
}
