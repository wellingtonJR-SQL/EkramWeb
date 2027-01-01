package br.com.ekram.api;

import br.com.ekram.excecao.NaoEncontradoException;
import br.com.ekram.model.Produto;
import br.com.ekram.servico.ProdutoServico;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoServico servico;

    public ProdutoController(ProdutoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<Dados> listar() {
        return servico.listarTodos().stream().map(Dados::de).toList();
    }

    @GetMapping("/{id}")
    public Dados buscar(@PathVariable int id) {
        return servico.buscarPorId(id).map(Dados::de)
                .orElseThrow(() -> new NaoEncontradoException("Produto " + id + " não encontrado."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dados cadastrar(@RequestBody Dados dados) {
        return Dados.de(servico.cadastrar(dados.paraProduto(0)));
    }

    @PutMapping("/{id}")
    public Dados atualizar(@PathVariable int id, @RequestBody Dados dados) {
        Produto produto = dados.paraProduto(id);
        servico.atualizar(produto);
        return Dados.de(produto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable int id) {
        servico.excluir(id);
    }

    /** Produto no formato das páginas. Número não informado vale zero. */
    public record Dados(Integer id, String nome, String fabricante, String descricao, String categoria, String ncm,
                        Integer quantidade, BigDecimal valor, Double pesoBruto, Double pesoLiquido,
                        Double largura, Double altura, String observacoes, Integer idFornecedor) {

        static Dados de(Produto p) {
            return new Dados(p.getId(), p.getNome(), p.getFabricante(), p.getDescricao(), p.getCategoria(),
                    p.getNcm(), p.getQuantidade(), p.getValor(), p.getPesoBruto(), p.getPesoLiquido(),
                    p.getLargura(), p.getAltura(), p.getObservacoes(), p.getIdFornecedor());
        }

        Produto paraProduto(int id) {
            return Produto.builder().id(id).nome(nome).fabricante(fabricante).descricao(descricao)
                    .categoria(categoria).ncm(ncm).quantidade(quantidade == null ? 0 : quantidade).valor(valor)
                    .pesoBruto(ouZero(pesoBruto)).pesoLiquido(ouZero(pesoLiquido))
                    .largura(ouZero(largura)).altura(ouZero(altura))
                    .observacoes(observacoes).idFornecedor(idFornecedor).build();
        }

        private static double ouZero(Double valor) {
            return valor == null ? 0 : valor;
        }
    }
}
