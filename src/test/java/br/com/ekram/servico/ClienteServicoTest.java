package br.com.ekram.servico;

import static br.com.ekram.apoio.DadosDeTeste.CPF_VALIDO;
import static br.com.ekram.apoio.DadosDeTeste.CPF_VALIDO_2;
import static br.com.ekram.apoio.DadosDeTeste.cliente;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ekram.excecao.RegraNegocioException;
import br.com.ekram.excecao.ValidacaoException;
import java.util.List;
import java.util.stream.Collectors;
import br.com.ekram.model.Cliente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes das regras de negócio de clientes. Usam o repositório em memória,
 * então rodam sem MySQL.
 */
public class ClienteServicoTest {

    private ClienteServico servico;

    @BeforeEach
    public void criarServicoEmMemoria() {
        servico = FabricaServicos.emMemoria().clientes();
    }

    @Test
    public void cadastroNormalizaOsDadosDigitados() {
        Cliente c = servico.cadastrar(cliente("  Maria Teste ", CPF_VALIDO));

        assertTrue(c.getId() > 0, "cliente deve receber um id");
        assertEquals("Maria Teste", c.getNome());
        assertEquals("52998224725", c.getCpf());
        assertEquals("cliente@email.com", c.getEmail());
        assertEquals("11987654321", c.getTelefone());
        assertEquals("SP", c.getEndereco().getUf());
        assertEquals("01310100", c.getEndereco().getCep());
    }

    @Test
    public void naoPermiteCpfDuplicado() {
        servico.cadastrar(cliente("Maria", CPF_VALIDO));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.cadastrar(cliente("João", "52998224725")));
        assertEquals("CPF já cadastrado para o cliente Maria.", erro.getMessage());
    }

    @Test
    public void rejeitaNomeVazioECpfInvalido() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> servico.cadastrar(cliente("", "123")));
        assertTrue(erro.getErros().contains("Nome é obrigatório."));
        assertTrue(erro.getErros().contains("CPF inválido."));
    }

    @Test
    public void atualizaClienteExistente() {
        Cliente c = servico.cadastrar(cliente("Maria", CPF_VALIDO));
        c.setTelefone("(11) 3456-7890");

        servico.atualizar(c);

        assertEquals("1134567890", servico.buscarPorId(c.getId()).orElseThrow().getTelefone());
    }

    @Test
    public void naoAtualizaClienteInexistente() {
        Cliente c = cliente("Maria", CPF_VALIDO);
        c.setId(999);
        assertThrows(RegraNegocioException.class, () -> servico.atualizar(c));
    }

    @Test
    public void excluiCliente() {
        Cliente c = servico.cadastrar(cliente("Maria", CPF_VALIDO));

        servico.excluir(c.getId());

        assertTrue(servico.buscarPorId(c.getId()).isEmpty());
        assertEquals(0, servico.contar());
    }

    @Test
    public void listaClientesEmOrdemAlfabetica() {
        servico.cadastrar(cliente("Zeca", CPF_VALIDO));
        servico.cadastrar(cliente("Ana", CPF_VALIDO_2));

        List<String> nomes = servico.listarTodos().stream().map(Cliente::getNome).collect(Collectors.toList());

        assertEquals(List.of("Ana", "Zeca"), nomes);
    }
}
