package br.com.ekram.api;

import br.com.ekram.excecao.NaoEncontradoException;
import br.com.ekram.model.Endereco;
import br.com.ekram.model.Fornecedor;
import br.com.ekram.model.Produto;
import br.com.ekram.servico.FornecedorServico;
import br.com.ekram.servico.ProdutoServico;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionOperations;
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
@RequestMapping("/api/fornecedores")
public class FornecedorController {

    private final FornecedorServico servico;
    private final ProdutoServico produtos;
    private final TransactionOperations transacao;

    public FornecedorController(FornecedorServico servico, ProdutoServico produtos, TransactionOperations transacao) {
        this.servico = servico;
        this.produtos = produtos;
        this.transacao = transacao;
    }

    @GetMapping
    public List<Dados> listar() {
        Map<Integer, Long> porFornecedor = produtos.listarTodos().stream()
                .filter(Produto::possuiFornecedor)
                .collect(Collectors.groupingBy(Produto::getIdFornecedor, Collectors.counting()));
        return servico.listarTodos().stream()
                .map(f -> Dados.de(f, porFornecedor.getOrDefault(f.getId(), 0L))).toList();
    }

    @GetMapping("/{id}")
    public Dados buscar(@PathVariable int id) {
        return servico.buscarPorId(id)
                .map(f -> Dados.de(f, produtos.listarPorFornecedor(id).size()))
                .orElseThrow(() -> new NaoEncontradoException("Fornecedor " + id + " não encontrado."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dados cadastrar(@RequestBody Dados dados) {
        return Dados.de(servico.cadastrar(dados.paraFornecedor(0)), 0);
    }

    @PutMapping("/{id}")
    public Dados atualizar(@PathVariable int id, @RequestBody Dados dados) {
        servico.atualizar(dados.paraFornecedor(id));
        return buscar(id);
    }

    /** Desvincular os produtos e excluir o fornecedor: ou acontecem os dois, ou nenhum. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable int id) {
        transacao.executeWithoutResult(status -> servico.excluir(id));
    }

    /** Fornecedor no formato das páginas. quantidadeProdutos é só de leitura. */
    public record Dados(Integer id, String razaoSocial, String nomeFantasia, String cnpj, String email,
                        String telefone, String cep, String logradouro, String bairro, String cidade, String uf,
                        Long quantidadeProdutos) {

        static Dados de(Fornecedor f, long quantidadeProdutos) {
            Endereco e = f.getEndereco();
            return new Dados(f.getId(), f.getRazaoSocial(), f.getNomeFantasia(), f.getCnpj(), f.getEmail(),
                    f.getTelefone(), e.getCep(), e.getLogradouro(), e.getBairro(), e.getCidade(), e.getUf(),
                    quantidadeProdutos);
        }

        Fornecedor paraFornecedor(int id) {
            return new Fornecedor(id, razaoSocial, nomeFantasia, cnpj, email, telefone,
                    new Endereco(cep, logradouro, bairro, cidade, uf));
        }
    }
}
