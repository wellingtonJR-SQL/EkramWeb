package br.com.ekram.config;

import br.com.ekram.model.Cliente;
import br.com.ekram.model.Endereco;
import br.com.ekram.model.Fornecedor;
import br.com.ekram.model.Perfil;
import br.com.ekram.model.Produto;
import br.com.ekram.servico.ClienteServico;
import br.com.ekram.servico.FornecedorServico;
import br.com.ekram.servico.ProdutoServico;
import br.com.ekram.servico.UsuarioServico;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

/**
 * Primeira execução, com o banco vazio: cria os usuários e, no modo de demonstração,
 * alguns cadastros fictícios. Se já houver usuários, não faz nada.
 */
@Component
public class CargaInicial implements ApplicationRunner {

    /** Senha das contas de demonstração. Só existem com ekram.demonstracao=true. */
    public static final String SENHA_DEMONSTRACAO = "ekram2026";

    private final UsuarioServico usuarios;
    private final ClienteServico clientes;
    private final FornecedorServico fornecedores;
    private final ProdutoServico produtos;
    private final TransactionOperations transacao;
    private final boolean demonstracao;
    private final String senhaMaster;

    public CargaInicial(UsuarioServico usuarios, ClienteServico clientes, FornecedorServico fornecedores,
                        ProdutoServico produtos, TransactionOperations transacao,
                        @Value("${ekram.demonstracao}") boolean demonstracao,
                        @Value("${ekram.senha-master:}") String senhaMaster) {
        this.usuarios = usuarios;
        this.clientes = clientes;
        this.fornecedores = fornecedores;
        this.produtos = produtos;
        this.transacao = transacao;
        this.demonstracao = demonstracao;
        this.senhaMaster = senhaMaster;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarios.contar() > 0) {
            return;
        }
        transacao.executeWithoutResult(status -> {
            if (demonstracao) {
                criarUsuariosDeDemonstracao();
                if (clientes.contar() + fornecedores.contar() + produtos.contar() == 0) {
                    criarCadastrosDeExemplo();
                }
            } else {
                criarMaster();
            }
        });
    }

    private void criarMaster() {
        if (senhaMaster.isBlank()) {
            throw new IllegalStateException("Primeira execução sem o modo de demonstração: informe a senha do "
                    + "usuário master em ekram.senha-master (ou na variável de ambiente EKRAM_SENHA_MASTER).");
        }
        usuarios.cadastrarInicial("Master", "master", senhaMaster, Perfil.MASTER);
    }

    private void criarUsuariosDeDemonstracao() {
        usuarios.cadastrarInicial("Marta Ribas", "master", SENHA_DEMONSTRACAO, Perfil.MASTER);
        usuarios.cadastrarInicial("Gustavo Prado", "gerente", SENHA_DEMONSTRACAO, Perfil.GERENTE);
        usuarios.cadastrarInicial("Alice Campos", "atendente", SENHA_DEMONSTRACAO, Perfil.ATENDENTE);
        usuarios.cadastrarInicial("Felipe Rocha", "financeiro", SENHA_DEMONSTRACAO, Perfil.FINANCEIRO);
    }

    /** Pessoas, empresas, CPFs e CNPJs inventados, os mesmos do protótipo da Etapa 8. */
    private void criarCadastrosDeExemplo() {
        cliente("Ana Paula Moreira", "10020030088", "11.222.333-4", "ana.moreira@email.example", "11970010001",
                new Endereco("01001000", "Rua das Acácias, 120", "Centro", "São Paulo", "SP"));
        cliente("Bruno Carvalho Lima", "20030040094", "", "bruno.lima@email.example", "21970010002",
                new Endereco("20010000", "Rua do Porto, 45", "Centro", "Rio de Janeiro", "RJ"));
        cliente("Carlos Dias", "30040050009", "22.333.444-5", "carlos.dias@email.example", "1133330003",
                new Endereco("09010000", "Av. Industrial, 900", "Jardim", "Santo André", "SP"));
        cliente("Débora Nunes", "40050060007", "", "", "31970010004",
                new Endereco("30110000", "Rua Minas, 77", "Funcionários", "Belo Horizonte", "MG"));
        cliente("Eduardo Teixeira", "50060070013", "33.444.555-6", "edu.teixeira@email.example", "41970010005",
                new Endereco("80010000", "Rua das Araucárias, 310", "Centro", "Curitiba", "PR"));

        int boaVista = fornecedor("Ferragens Boa Vista LTDA", "Boa Vista Ferragens", "10020030000113",
                "vendas@boavista.example", "1133330101",
                new Endereco("03010000", "Rua do Ferro, 500", "Brás", "São Paulo", "SP"));
        int eletrica = fornecedor("Casa Elétrica Norte Comércio LTDA", "Elétrica Norte", "20030040000193",
                "pedidos@eletricanorte.example", "1133330202",
                new Endereco("02010000", "Av. da Luz, 88", "Santana", "São Paulo", "SP"));
        int tintas = fornecedor("Tintas Aurora S.A.", "Tintas Aurora", "30040050000163",
                "comercial@tintasaurora.example", "1933330303",
                new Endereco("13010000", "Rod. das Cores, km 12", "Distrito Industrial", "Campinas", "SP"));

        produto("Parafuso sextavado 1/4\" x 2\"", "Fixar", "Aço zincado", "Fixação", "73181500", 850, "0.45", boaVista);
        produto("Porca sextavada 1/4\"", "Fixar", "Aço zincado", "Fixação", "73181600", 1200, "0.18", boaVista);
        produto("Arruela lisa 1/4\"", "Fixar", "Aço zincado", "Fixação", "73182200", 10, "0.12", boaVista);
        produto("Furadeira de impacto 650 W", "Motriz", "Mandril de 13 mm, 220 V", "Ferramentas", "84672100", 6,
                "289.90", boaVista);
        produto("Chave de fenda 5 mm", "Motriz", "Cabo emborrachado", "Ferramentas", "82054000", 42, "18.50", boaVista);
        produto("Trena 5 m", "Motriz", "Fita de aço com trava", "Ferramentas", "90178010", 11, "24.90", boaVista);
        produto("Tinta acrílica branca 18 L", "Aurora", "Acabamento fosco", "Pintura", "32091010", 14, "319.00", tintas);
        produto("Rolo de lã 23 cm", "Aurora", "Com cabo", "Pintura", "96034010", 3, "21.90", tintas);
        produto("Cabo flexível 2,5 mm² (100 m)", "Condul", "Rolo azul, 750 V", "Elétrica", "85444900", 8, "189.90",
                eletrica);
        produto("Disjuntor monopolar 20 A", "Condul", "Curva C", "Elétrica", "85362000", 37, "14.90", eletrica);
        produto("Lâmpada LED 9 W", "Claris", "Base E27, luz branca", "Elétrica", "85395200", 0, "9.90", eletrica);
        produto("Luva de proteção (par)", "Segura", "Tamanho M", "Segurança", "61161000", 25, "12.75", null);
    }

    private void cliente(String nome, String cpf, String rg, String email, String telefone, Endereco endereco) {
        clientes.cadastrar(new Cliente(0, nome, cpf, rg, email, telefone, endereco));
    }

    private int fornecedor(String razaoSocial, String nomeFantasia, String cnpj, String email, String telefone,
                           Endereco endereco) {
        return fornecedores.cadastrar(
                new Fornecedor(0, razaoSocial, nomeFantasia, cnpj, email, telefone, endereco)).getId();
    }

    private void produto(String nome, String fabricante, String descricao, String categoria, String ncm,
                         int quantidade, String valor, Integer idFornecedor) {
        produtos.cadastrar(Produto.builder().nome(nome).fabricante(fabricante).descricao(descricao)
                .categoria(categoria).ncm(ncm).quantidade(quantidade).valor(valor)
                .idFornecedor(idFornecedor).build());
    }
}
