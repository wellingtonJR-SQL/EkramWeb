package br.com.ekram.validacao;

import br.com.ekram.excecao.ValidacaoException;
import java.util.ArrayList;
import java.util.List;
import br.com.ekram.model.Fornecedor;

public class ValidadorFornecedor implements Validador<Fornecedor> {

    private final ValidadorEndereco validadorEndereco;

    public ValidadorFornecedor(ValidadorEndereco validadorEndereco) {
        this.validadorEndereco = validadorEndereco;
    }

    @Override
    public void validar(Fornecedor f) {
        List<String> erros = new ArrayList<>();
        if (ValidadorEndereco.vazio(f.getRazaoSocial())) {
            erros.add("Razão social é obrigatória.");
        }
        if (!Documentos.cnpjValido(f.getCnpj())) {
            erros.add("CNPJ inválido.");
        }
        if (!ValidadorEndereco.vazio(f.getEmail()) && !Documentos.emailValido(f.getEmail())) {
            erros.add("E-mail inválido.");
        }
        if (!ValidadorEndereco.vazio(f.getTelefone()) && f.getTelefone().length() < 10) {
            erros.add("Telefone deve ter DDD + número.");
        }
        validadorEndereco.validar(f.getEndereco(), erros);
        if (!erros.isEmpty()) {
            throw new ValidacaoException(erros);
        }
    }
}
