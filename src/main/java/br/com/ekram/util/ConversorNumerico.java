package br.com.ekram.util;

import java.math.BigDecimal;

/**
 * Converte textos digitados pelo usuário ("1.234,56" ou "1234.56") em números.
 *
 * Substitui as várias chamadas Double.parseDouble(tf.getText().replace(",", "."))
 * espalhadas por Principal e TelaProdutos.
 */
public final class ConversorNumerico {

    private ConversorNumerico() {
    }

    public static BigDecimal paraDecimal(String texto) {
        String t = Formatador.limpar(texto);
        if (t.isEmpty()) {
            return BigDecimal.ZERO;
        }
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor numérico inválido: \"" + texto + "\"", e);
        }
    }

    public static double paraDouble(String texto) {
        return paraDecimal(texto).doubleValue();
    }

    public static int paraInteiro(String texto) {
        try {
            return paraDecimal(texto).intValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Valor inteiro inválido: \"" + texto + "\"", e);
        }
    }
}
