package br.com.ekram.api;

import java.util.List;

/** Corpo das respostas de erro da API: { "erros": [ { "campo": "cpf", "mensagem": "..." } ] }. */
public record RespostaErro(List<Erro> erros) {

    /** Campo nulo quando o erro não pertence a um campo do formulário. */
    public record Erro(String campo, String mensagem) {
    }

    public static RespostaErro de(String campo, String mensagem) {
        return new RespostaErro(List.of(new Erro(campo, mensagem)));
    }

    public static RespostaErro de(List<String> mensagens) {
        return new RespostaErro(mensagens.stream().map(m -> new Erro(null, m)).toList());
    }
}
