package br.com.ekram.banco;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ekram.apoio.DadosDeTeste;
import br.com.ekram.config.ConfiguracaoServidor;
import br.com.ekram.excecao.RegraNegocioException;
import br.com.ekram.model.Cliente;
import br.com.ekram.model.Fornecedor;
import br.com.ekram.model.Produto;
import br.com.ekram.servico.ClienteServico;
import br.com.ekram.servico.FornecedorServico;
import br.com.ekram.servico.ProdutoServico;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionOperations;

/**
 * Caso CT11: os mesmos serviços gravando no MySQL de verdade.
 *
 * Só roda quando pedido, e só em um banco cujo nome termina em "_teste":
 * EKRAM_TESTE_MYSQL=sim e EKRAM_DB_BANCO=ekram_web_teste. Apaga o que cria.
 */
@SpringBootTest(properties = {"ekram.demonstracao=false", "ekram.senha-master=somente-teste"})
@EnabledIfEnvironmentVariable(named = "EKRAM_TESTE_MYSQL", matches = "sim")
class BancoMySQLTest {

    @Autowired private ClienteServico clientes;
    @Autowired private FornecedorServico fornecedores;
    @Autowired private ProdutoServico produtos;
    @Autowired private TransactionOperations transacao;
    @Autowired private ConfiguracaoServidor config;

    @BeforeAll
    static void exigirBancoDeTeste() {
        String banco = System.getenv("EKRAM_DB_BANCO");
        assertTrue(banco != null && banco.endsWith("_teste"), "Use um banco separado, com nome terminado em _teste.");
    }

    @Test
    void gravaAlteraEExcluiCliente() {
        Cliente cliente = clientes.cadastrar(DadosDeTeste.cliente("Teste CT11", DadosDeTeste.CPF_VALIDO));
        try {
            assertThrows(RegraNegocioException.class, () -> clientes.cadastrar(DadosDeTeste.cliente("Teste CT11", DadosDeTeste.CPF_VALIDO)));
            cliente.setTelefone("1134567890");
            clientes.atualizar(cliente);
            assertEquals("1134567890", clientes.buscarPorId(cliente.getId()).orElseThrow().getTelefone());
        } finally {
            clientes.excluir(cliente.getId());
        }
        assertFalse(clientes.buscarPorId(cliente.getId()).isPresent());
    }

    @Test
    void exclusaoDeFornecedorETudoOuNada() {
        Fornecedor fornecedor = fornecedores.cadastrar(DadosDeTeste.fornecedor("Fornecedor CT11", DadosDeTeste.CNPJ_VALIDO));
        Produto produto = produtos.cadastrar(Produto.builder().nome("Produto de teste").valor("2.50")
                .quantidade(4).idFornecedor(fornecedor.getId()).build());
        try {
            transacao.executeWithoutResult(status -> {
                fornecedores.excluir(fornecedor.getId());
                status.setRollbackOnly();
            });
            assertTrue(fornecedores.buscarPorId(fornecedor.getId()).isPresent());
            assertEquals(fornecedor.getId(), produtos.buscarPorId(produto.getId()).orElseThrow().getIdFornecedor());

            fornecedores.excluir(fornecedor.getId());
            assertNull(produtos.buscarPorId(produto.getId()).orElseThrow().getIdFornecedor());
        } finally {
            produtos.excluir(produto.getId());
        }
    }

    @Test
    void aSenhaDoBancoNaoApareceNoTextoDaConfiguracao() {
        assertFalse(config.possuiSenha() && config.toString().contains(config.getSenha()));
    }
}
