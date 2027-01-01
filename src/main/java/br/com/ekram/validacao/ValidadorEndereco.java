package br.com.ekram.validacao;

import java.util.List;
import br.com.ekram.model.Endereco;

/**
 * Validação de endereço, reaproveitada por clientes e fornecedores (composição).
 */
public class ValidadorEndereco {

    /** Adiciona em {@code erros} os problemas encontrados no endereço. */
    public void validar(Endereco e, List<String> erros) {
        if (e == null) {
            erros.add("Endereço é obrigatório.");
            return;
        }
        if (!vazio(e.getCep()) && e.getCep().length() != 8) {
            erros.add("CEP deve ter 8 dígitos.");
        }
        if (!vazio(e.getUf()) && !Documentos.ufValida(e.getUf())) {
            erros.add("UF inválida: " + e.getUf());
        }
    }

    static boolean vazio(String s) {
        return s == null || s.isBlank();
    }
}
