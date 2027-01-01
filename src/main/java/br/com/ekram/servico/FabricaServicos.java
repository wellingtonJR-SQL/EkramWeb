package br.com.ekram.servico;

import br.com.ekram.repositorio.ClienteRepositorio;
import br.com.ekram.repositorio.FornecedorRepositorio;
import br.com.ekram.repositorio.ProdutoRepositorio;
import br.com.ekram.repositorio.jdbc.ClienteRepositorioJdbc;
import br.com.ekram.repositorio.jdbc.FabricaConexao;
import br.com.ekram.repositorio.jdbc.FornecedorRepositorioJdbc;
import br.com.ekram.repositorio.jdbc.ProdutoRepositorioJdbc;
import br.com.ekram.repositorio.memoria.ClienteRepositorioMemoria;
import br.com.ekram.repositorio.memoria.FornecedorRepositorioMemoria;
import br.com.ekram.repositorio.memoria.ProdutoRepositorioMemoria;
import br.com.ekram.validacao.ValidadorCliente;
import br.com.ekram.validacao.ValidadorEndereco;
import br.com.ekram.validacao.ValidadorFornecedor;
import br.com.ekram.validacao.ValidadorProduto;

/**
 * Monta os serviços já com suas dependências (Composition Root / Factory).
 * É o único lugar que conhece as classes concretas; telas desktop, servlets
 * ou controladores web apenas pedem os serviços prontos.
 */
public class FabricaServicos {

    private final ClienteServico clientes;
    private final FornecedorServico fornecedores;
    private final ProdutoServico produtos;
    private final PainelServico painel;

    public FabricaServicos(ClienteRepositorio cr, FornecedorRepositorio fr, ProdutoRepositorio pr) {
        ValidadorEndereco ve = new ValidadorEndereco();
        this.clientes = new ClienteServico(cr, new ValidadorCliente(ve));
        this.fornecedores = new FornecedorServico(fr, pr, new ValidadorFornecedor(ve));
        this.produtos = new ProdutoServico(pr, fr, new ValidadorProduto());
        this.painel = new PainelServico(clientes, fornecedores, produtos);
    }

    /** Serviços gravando em memória (testes e protótipos). */
    public static FabricaServicos emMemoria() {
        return new FabricaServicos(new ClienteRepositorioMemoria(), new FornecedorRepositorioMemoria(),
                new ProdutoRepositorioMemoria());
    }

    /** Serviços gravando no banco da fábrica de conexões (na web, o pool de conexões do Spring). */
    public static FabricaServicos jdbc(FabricaConexao fc) {
        return new FabricaServicos(new ClienteRepositorioJdbc(fc), new FornecedorRepositorioJdbc(fc),
                new ProdutoRepositorioJdbc(fc));
    }

    public ClienteServico clientes() { return clientes; }
    public FornecedorServico fornecedores() { return fornecedores; }
    public ProdutoServico produtos() { return produtos; }
    public PainelServico painel() { return painel; }
}
