package br.com.ekram.validacao;

import br.com.ekram.excecao.ValidacaoException;
import java.util.ArrayList;
import java.util.List;
import br.com.ekram.model.Cliente;

public class ValidadorCliente implements Validador<Cliente> {

    private final ValidadorEndereco validadorEndereco;

    public ValidadorCliente(ValidadorEndereco validadorEndereco) {
        this.validadorEndereco = validadorEndereco;
    }

    @Override
    public void validar(Cliente c) {
        List<String> erros = new ArrayList<>();
        if (ValidadorEndereco.vazio(c.getNome())) {
            erros.add("Nome é obrigatório.");
        }
        if (!Documentos.cpfValido(c.getCpf())) {
            erros.add("CPF inválido.");
        }
        if (!ValidadorEndereco.vazio(c.getEmail()) && !Documentos.emailValido(c.getEmail())) {
            erros.add("E-mail inválido.");
        }
        if (!ValidadorEndereco.vazio(c.getTelefone()) && c.getTelefone().length() < 10) {
            erros.add("Telefone deve ter DDD + número.");
        }
        validadorEndereco.validar(c.getEndereco(), erros);
        if (!erros.isEmpty()) {
            throw new ValidacaoException(erros);
        }
    }
}
