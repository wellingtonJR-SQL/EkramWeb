package br.com.ekram.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.ekram.excecao.RegraNegocioException;
import br.com.ekram.excecao.ValidacaoException;
import br.com.ekram.model.Perfil;
import br.com.ekram.model.Usuario;
import br.com.ekram.repositorio.memoria.UsuarioRepositorioMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UsuarioServicoTest {

    private UsuarioServico servico;
    private Usuario master;
    private Usuario gerente;

    @BeforeEach
    void preparar() {
        servico = new UsuarioServico(new UsuarioRepositorioMemoria(), senha -> "hash:" + senha);
        master = servico.cadastrarInicial("Marta", "master", "segredo-1", Perfil.MASTER);
        gerente = servico.cadastrarInicial("Gustavo", "gerente", "segredo-2", Perfil.GERENTE);
    }

    @Test
    void guardaOHashENaoASenha() {
        assertEquals("hash:segredo-1", master.getSenhaHash());
    }

    @Test
    void loginRepetidoERecusadoMesmoComMaiusculas() {
        assertThrows(RegraNegocioException.class,
                () -> servico.cadastrar("Outra", " MASTER ", "segredo-3", Perfil.ATENDENTE, master));
    }

    @Test
    void senhaCurtaERecusada() {
        assertThrows(ValidacaoException.class,
                () -> servico.cadastrar("Ana", "ana", "1234567", Perfil.ATENDENTE, master));
    }

    @Test
    void senhaVaziaNaAlteracaoMantemAAtual() {
        Usuario alterado = servico.atualizar(gerente.getId(), "Gustavo P.", "gerente", "", Perfil.GERENTE, master);
        assertEquals("hash:segredo-2", alterado.getSenhaHash());
    }

    @Test
    void somenteMasterMexeEmMaster() {
        assertThrows(RegraNegocioException.class,
                () -> servico.cadastrar("Novo", "novo", "segredo-3", Perfil.MASTER, gerente));
        assertThrows(RegraNegocioException.class, () -> servico.excluir(master.getId(), gerente));
    }

    @Test
    void oUnicoMasterNaoPodeSerRebaixado() {
        assertThrows(RegraNegocioException.class,
                () -> servico.atualizar(master.getId(), "Marta", "master", "", Perfil.GERENTE, master));
    }

    @Test
    void ninguemExcluiOProprioUsuario() {
        assertThrows(RegraNegocioException.class, () -> servico.excluir(master.getId(), master));
    }
}
