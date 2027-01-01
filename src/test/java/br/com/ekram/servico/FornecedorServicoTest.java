package br.com.ekram.servico;

import static br.com.ekram.apoio.DadosDeTeste.CNPJ_VALIDO;
import static br.com.ekram.apoio.DadosDeTeste.fornecedor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ekram.excecao.RegraNegocioException;
import br.com.ekram.excecao.ValidacaoException;
import br.com.ekram.model.Fornecedor;
import br.com.ekram.model.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes das regras de negócio de fornecedores (repositórios em memória).
 */
public class FornecedorServicoTest {

    private FabricaServicos servicos;

    @BeforeEach
    public void criarServicosEmMemoria() {
        servicos = FabricaServicos.emMemoria();
    }

    @Test
    public void cadastraFornecedorComCnpjSemMascara() {
        Fornecedor f = servicos.fornecedores().cadastrar(fornecedor("Fornecedor Teste LTDA", CNPJ_VALIDO));

        assertTrue(f.getId() > 0);
        assertEquals("11222333000181", f.getCnpj());
    }

    @Test
    public void naoPermiteCnpjDuplicado() {
        servicos.fornecedores().cadastrar(fornecedor("Fornecedor Teste LTDA", CNPJ_VALIDO));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servicos.fornecedores().cadastrar(fornecedor("Outra Empresa", "11222333000181")));
        assertEquals("CNPJ já cadastrado para Fornecedor Teste LTDA.", erro.getMessage());
    }

    @Test
    public void rejeitaCnpjInvalido() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> servicos.fornecedores().cadastrar(fornecedor("Outra Empresa", "123")));
        assertTrue(erro.getErros().contains("CNPJ inválido."));
    }

    @Test
    public void excluirFornecedorDeixaSeusProdutosSemFornecedor() {
        Fornecedor f = servicos.fornecedores().cadastrar(fornecedor("Fornecedor Teste LTDA", CNPJ_VALIDO));
        Produto p = servicos.produtos().cadastrar(
                Produto.builder().nome("Parafuso").quantidade(5).idFornecedor(f.getId()).build());

        servicos.fornecedores().excluir(f.getId());

        assertFalse(servicos.produtos().buscarPorId(p.getId()).orElseThrow().possuiFornecedor());
        assertEquals(1, servicos.produtos().contar(), "o produto continua cadastrado");
    }
}
