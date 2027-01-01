package br.com.ekram.api;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Login, perfis e cadastros pela API (casos CT01 a CT15 do plano de testes), sem MySQL. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("memoria")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApiTest {

    @Autowired
    private MockMvc mvc;

    private MockHttpSession entrar(String login) throws Exception {
        return (MockHttpSession) mvc.perform(formLogin("/api/login").user("login", login)
                        .password("senha", "ekram2026"))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
    }

    private ResultActions enviar(MockHttpSession sessao, MockHttpServletRequestBuilder pedido, String json)
            throws Exception {
        return mvc.perform(pedido.session(sessao).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void semLoginNaoVeDadosNemPaginas() throws Exception {
        mvc.perform(get("/api/clientes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/clientes.html")).andExpect(redirectedUrl("/index.html"));
    }

    @Test
    void ct12SenhaErradaEUsuarioInexistenteRecebemAMesmaResposta() throws Exception {
        for (String[] conta : new String[][]{{"master", "errada123"}, {"ninguem", "ekram2026"}}) {
            mvc.perform(formLogin("/api/login").user("login", conta[0]).password("senha", conta[1]))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.erros[0].mensagem").value("Usuário ou senha inválidos."));
        }
    }

    @Test
    void gravacaoSemCodigoCsrfERecusada() throws Exception {
        mvc.perform(post("/api/clientes").session(entrar("master")).contentType(MediaType.APPLICATION_JSON)
                .content("{}")).andExpect(status().isForbidden());
    }

    @Test
    void ct13AtendenteNaoAbreORelatorio() throws Exception {
        MockHttpSession sessao = entrar("atendente");
        mvc.perform(get("/api/relatorio").session(sessao)).andExpect(status().isForbidden());
        mvc.perform(get("/relatorio.html").session(sessao)).andExpect(redirectedUrl("/acesso-negado.html"));
    }

    @Test
    void ct14CadaPerfilAcessaSoOSeu() throws Exception {
        String[] areas = {"clientes", "fornecedores", "produtos", "reposicao", "relatorio", "usuarios"};
        int[] financeiro = {200, 200, 200, 200, 200, 403};
        int[] gerente = {200, 200, 403, 403, 200, 200};
        MockHttpSession sessaoFinanceiro = entrar("financeiro");
        MockHttpSession sessaoGerente = entrar("gerente");
        for (int i = 0; i < areas.length; i++) {
            mvc.perform(get("/api/" + areas[i]).session(sessaoFinanceiro)).andExpect(status().is(financeiro[i]));
            mvc.perform(get("/api/" + areas[i]).session(sessaoGerente)).andExpect(status().is(gerente[i]));
        }
    }

    @Test
    void ct01a05CicloDoCliente() throws Exception {
        MockHttpSession sessao = entrar("master");
        String cliente = "{\"nome\":\"Teste\",\"cpf\":\"529.982.247-25\",\"uf\":\"sp\"}";
        enviar(sessao, post("/api/clientes"), cliente).andExpect(status().isCreated())
                .andExpect(jsonPath("$.cpf").value("52998224725"))
                .andExpect(jsonPath("$.uf").value("SP"))
                .andExpect(jsonPath("$.id").value(6));
        enviar(sessao, post("/api/clientes"), cliente).andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros[0].campo").value("cpf"));
        enviar(sessao, post("/api/clientes"), "{\"nome\":\"\",\"cpf\":\"111.111.111-11\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.length()").value(2));
        enviar(sessao, put("/api/clientes/6"), cliente.replace("\"uf\"", "\"telefone\":\"11 3456-7890\",\"uf\""))
                .andExpect(jsonPath("$.telefone").value("1134567890"));
        enviar(sessao, delete("/api/clientes/6"), "").andExpect(status().isNoContent());
        mvc.perform(get("/api/clientes/6").session(sessao)).andExpect(status().isNotFound());
    }

    @Test
    void ct09ExcluirFornecedorMantemOProduto() throws Exception {
        MockHttpSession sessao = entrar("master");
        mvc.perform(get("/api/fornecedores/3").session(sessao))
                .andExpect(jsonPath("$.quantidadeProdutos").value(2));
        enviar(sessao, delete("/api/fornecedores/3"), "").andExpect(status().isNoContent());
        mvc.perform(get("/api/produtos").session(sessao))
                .andExpect(jsonPath("$.length()").value(12));
    }

    @Test
    void ct10e15PainelEReposicao() throws Exception {
        MockHttpSession sessao = entrar("master");
        mvc.perform(get("/api/painel").session(sessao))
                .andExpect(jsonPath("$.produtos").value(12))
                .andExpect(jsonPath("$.paraRepor.length()").value(5));
        mvc.perform(get("/api/reposicao").session(sessao))
                .andExpect(jsonPath("$.quantidadeProdutos").value(5))
                .andExpect(jsonPath("$.custoTotal").value(22260.50));
    }

    @Test
    void valorEMedidasAcimaDoLimiteSaoExplicados() throws Exception {
        MockHttpSession sessao = entrar("master");
        enviar(sessao, post("/api/produtos"), "{\"nome\":\"Caro\",\"valor\":1000000000,\"pesoBruto\":1000000}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].mensagem").value("O valor máximo é R$ 999.999.999,99."))
                .andExpect(jsonPath("$.erros[1].mensagem").value("Pesos e dimensões vão até 999.999,999."));
    }

    @Test
    void valorRespondidoEOMesmoQueFoiGravado() throws Exception {
        enviar(entrar("master"), post("/api/produtos"), "{\"nome\":\"Centavos\",\"valor\":1.005}")
                .andExpect(jsonPath("$.valor").value(1.01));
    }

    @Test
    void perfilAlteradoDerrubaASessaoAberta() throws Exception {
        MockHttpSession master = entrar("master");
        MockHttpSession atendente = entrar("atendente");
        enviar(master, put("/api/usuarios/3"),
                "{\"nome\":\"Alice Campos\",\"login\":\"atendente\",\"perfil\":\"Gerente\"}")
                .andExpect(status().isOk());
        mvc.perform(get("/api/clientes").session(atendente)).andExpect(status().isUnauthorized());
    }
}
