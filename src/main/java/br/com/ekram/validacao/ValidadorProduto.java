package br.com.ekram.validacao;

import br.com.ekram.excecao.ValidacaoException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import br.com.ekram.model.Produto;

public class ValidadorProduto implements Validador<Produto> {

    @Override
    public void validar(Produto p) {
        List<String> erros = new ArrayList<>();
        if (ValidadorEndereco.vazio(p.getNome())) {
            erros.add("Nome do produto é obrigatório.");
        }
        if (p.getQuantidade() < 0) {
            erros.add("Quantidade não pode ser negativa.");
        }
        if (p.getValor().compareTo(BigDecimal.ZERO) < 0) {
            erros.add("Valor não pode ser negativo.");
        }
        if (p.getPesoBruto() < 0 || p.getPesoLiquido() < 0 || p.getLargura() < 0 || p.getAltura() < 0) {
            erros.add("Pesos e dimensões não podem ser negativos.");
        }
        if (p.getPesoLiquido() > p.getPesoBruto() && p.getPesoBruto() > 0) {
            erros.add("Peso líquido não pode ser maior que o peso bruto.");
        }
        if (!ValidadorEndereco.vazio(p.getNcm()) && p.getNcm().length() != 8) {
            erros.add("NCM deve ter 8 dígitos.");
        }
        if (!erros.isEmpty()) {
            throw new ValidacaoException(erros);
        }
    }
}
