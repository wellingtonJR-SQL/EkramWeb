package br.com.ekram.api;

import br.com.ekram.excecao.NaoEncontradoException;
import br.com.ekram.model.Cliente;
import br.com.ekram.model.Endereco;
import br.com.ekram.servico.ClienteServico;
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
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteServico servico;

    public ClienteController(ClienteServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<Dados> listar() {
        return servico.listarTodos().stream().map(Dados::de).toList();
    }

    @GetMapping("/{id}")
    public Dados buscar(@PathVariable int id) {
        return servico.buscarPorId(id).map(Dados::de)
                .orElseThrow(() -> new NaoEncontradoException("Cliente " + id + " não encontrado."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dados cadastrar(@RequestBody Dados dados) {
        return Dados.de(servico.cadastrar(dados.paraCliente(0)));
    }

    @PutMapping("/{id}")
    public Dados atualizar(@PathVariable int id, @RequestBody Dados dados) {
        Cliente cliente = dados.paraCliente(id);
        servico.atualizar(cliente);
        return Dados.de(cliente);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable int id) {
        servico.excluir(id);
    }

    /** Cliente no formato das páginas: endereço junto com os outros campos. */
    public record Dados(Integer id, String nome, String cpf, String rg, String email, String telefone,
                        String cep, String logradouro, String bairro, String cidade, String uf) {

        static Dados de(Cliente c) {
            Endereco e = c.getEndereco();
            return new Dados(c.getId(), c.getNome(), c.getCpf(), c.getRg(), c.getEmail(), c.getTelefone(),
                    e.getCep(), e.getLogradouro(), e.getBairro(), e.getCidade(), e.getUf());
        }

        Cliente paraCliente(int id) {
            return new Cliente(id, nome, cpf, rg, email, telefone,
                    new Endereco(cep, logradouro, bairro, cidade, uf));
        }
    }
}
