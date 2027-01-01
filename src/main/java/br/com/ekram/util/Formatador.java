package br.com.ekram.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formatação e limpeza de textos (CPF, CNPJ, telefone, CEP, moeda).
 *
 * No desktop, os métodos digitos(), fmtCpf(), fmtTel() e fmtCep() estavam
 * copiados em Principal, TelaClientes e TelaFornecedores (code smell
 * "Duplicated Code"). Foram movidos para cá ("Extract Class" / "Move Method")
 * e agora podem ser usados tanto pelas telas Swing quanto pelas páginas web.
 */
public final class Formatador {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private Formatador() {
    }

    /** Remove tudo que não for dígito. Nulo vira texto vazio. */
    public static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("[^0-9]", "");
    }

    /** Remove espaços das pontas. Nulo vira texto vazio. */
    public static String limpar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    public static String cpf(String cpf) {
        return aplicarMascara(cpf, 11, "(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }

    public static String cnpj(String cnpj) {
        return aplicarMascara(cnpj, 14, "(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
    }

    public static String telefone(String telefone) {
        String d = somenteDigitos(telefone);
        if (d.length() == 11) {
            return d.replaceAll("(\\d{2})(\\d{5})(\\d{4})", "($1) $2-$3");
        }
        return aplicarMascara(d, 10, "(\\d{2})(\\d{4})(\\d{4})", "($1) $2-$3");
    }

    public static String cep(String cep) {
        return aplicarMascara(cep, 8, "(\\d{5})(\\d{3})", "$1-$2");
    }

    public static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor == null ? BigDecimal.ZERO : valor);
    }

    private static String aplicarMascara(String valor, int tamanho, String regex, String mascara) {
        String d = somenteDigitos(valor);
        return d.length() == tamanho ? d.replaceAll(regex, mascara) : d;
    }
}
