package br.com.ekram.api;

import br.com.ekram.model.Fornecedor;
import br.com.ekram.model.Permissao;
import br.com.ekram.model.Produto;
import br.com.ekram.seguranca.UsuarioConectado;
import br.com.ekram.servico.CalculadoraEstoque;
import br.com.ekram.servico.PainelServico;
import br.com.ekram.servico.ProdutoServico;
import br.com.ekram.servico.RelatorioServico;
import br.com.ekram.servico.ReposicaoServico;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Consultas que reúnem vários cadastros: painel, lista de compras e relatório. */
@RestController
public class EstoqueController {

    private final PainelServico painel;
    private final ProdutoServico produtos;
    private final ReposicaoServico reposicao;
    private final RelatorioServico relatorio;

    public EstoqueController(PainelServico painel, ProdutoServico produtos, ReposicaoServico reposicao,
                             RelatorioServico relatorio) {
        this.painel = painel;
        this.produtos = produtos;
        this.reposicao = reposicao;
        this.relatorio = relatorio;
    }

    /** Cada perfil recebe só os números que pode ver; os outros vão nulos. */
    @GetMapping("/api/painel")
    public Painel painel(@AuthenticationPrincipal UsuarioConectado conectado) {
        PainelServico.Resumo r = painel.resumo();
        int minimo = CalculadoraEstoque.ESTOQUE_MINIMO_PADRAO;
        List<ItemParaRepor> paraRepor = !pode(conectado, Permissao.REPOSICAO) ? null
                : produtos.listarParaReposicao(minimo).stream()
                        .sorted(Comparator.comparingInt(Produto::getQuantidade))
                        .map(p -> new ItemParaRepor(p.getNome(), p.getQuantidade()))
                        .toList();
        return new Painel(r.clientes(), r.fornecedores(),
                pode(conectado, Permissao.PRODUTOS) ? r.produtos() : null,
                pode(conectado, Permissao.RELATORIO) ? r.valorEstoque() : null,
                minimo, paraRepor);
    }

    @GetMapping("/api/reposicao")
    public ListaDeCompras reposicao(@RequestParam(defaultValue = "10") int minimo,
                                    @RequestParam(defaultValue = "50") int desejado) {
        return ListaDeCompras.de(reposicao.montar(minimo, desejado));
    }

    /** fornecedor=0 traz só os produtos sem fornecedor. */
    @GetMapping("/api/relatorio")
    public Relatorio relatorio(@RequestParam(required = false) String categoria,
                               @RequestParam(required = false) Integer fornecedor) {
        return Relatorio.de(relatorio.gerar(categoria, fornecedor));
    }

    private static boolean pode(UsuarioConectado conectado, Permissao permissao) {
        return conectado.getAuthorities().stream().anyMatch(a -> permissao.name().equals(a.getAuthority()));
    }

    public record Painel(int clientes, int fornecedores, Integer produtos, BigDecimal valorEstoque,
                         int estoqueMinimo, List<ItemParaRepor> paraRepor) {
    }

    public record ItemParaRepor(String nome, int quantidade) {
    }

    public record ListaDeCompras(int minimo, int desejado, int quantidadeProdutos, BigDecimal custoTotal,
                                 List<Grupo> grupos) {

        static ListaDeCompras de(ReposicaoServico.Lista l) {
            return new ListaDeCompras(l.estoqueMinimo(), l.estoqueDesejado(), l.quantidadeProdutos(),
                    l.custoTotal(), l.grupos().stream().map(Grupo::de).toList());
        }
    }

    /** Os dados do fornecedor vão nulos no grupo de produtos sem fornecedor. */
    public record Grupo(String razaoSocial, String nomeFantasia, String telefone, String email,
                        BigDecimal total, List<Item> itens) {

        static Grupo de(ReposicaoServico.Grupo g) {
            Fornecedor f = g.fornecedor() == null ? new Fornecedor() : g.fornecedor();
            return new Grupo(f.getRazaoSocial(), f.getNomeFantasia(), f.getTelefone(), f.getEmail(), g.total(),
                    g.itens().stream().map(Item::de).toList());
        }
    }

    public record Item(String nome, int quantidade, int comprar, BigDecimal valor, BigDecimal custo) {

        static Item de(ReposicaoServico.Item i) {
            return new Item(i.produto().getNome(), i.produto().getQuantidade(), i.comprar(),
                    i.produto().getValor(), i.custo());
        }
    }

    public record Opcao(int id, String nome) {
    }

    public record Relatorio(List<String> categorias, List<Opcao> fornecedores, BigDecimal valorTotal, long unidades,
                            List<RelatorioServico.Total> porCategoria, List<RelatorioServico.Total> porFornecedor,
                            List<RelatorioServico.Linha> produtos) {

        static Relatorio de(RelatorioServico.Relatorio r) {
            return new Relatorio(r.categorias(),
                    r.fornecedores().entrySet().stream().map(e -> new Opcao(e.getKey(), e.getValue())).toList(),
                    r.valorTotal(), r.unidades(), r.porCategoria(), r.porFornecedor(), r.produtos());
        }
    }
}
