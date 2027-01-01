package br.com.ekram.validacao;

import java.util.Set;
import java.util.regex.Pattern;
import br.com.ekram.util.Formatador;

/**
 * Regras de validação de documentos e campos brasileiros.
 * O sistema desktop não validava nada além do UNIQUE do banco.
 */
public final class Documentos {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private static final Set<String> UFS = Set.of(
        "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA",
        "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");

    private Documentos() {
    }

    public static boolean cpfValido(String cpf) {
        String d = Formatador.somenteDigitos(cpf);
        if (d.length() != 11 || todosIguais(d)) {
            return false;
        }
        return d.substring(9).equals(digitosVerificadoresCpf(d.substring(0, 9)));
    }

    public static boolean cnpjValido(String cnpj) {
        String d = Formatador.somenteDigitos(cnpj);
        if (d.length() != 14 || todosIguais(d)) {
            return false;
        }
        return d.substring(12).equals(digitosVerificadoresCnpj(d.substring(0, 12)));
    }

    /**
     * Calcula os dois dígitos verificadores do CPF (módulo 11) a partir dos
     * 9 primeiros dígitos. Ex.: "529982247" devolve "25".
     * Separado de cpfValido() na Etapa 7 para que o cálculo seja testado sozinho.
     */
    public static String digitosVerificadoresCpf(String base) {
        String d = exigirDigitos(base, 9, "A base do CPF");
        int dv1 = digitoVerificador(d, 10);
        int dv2 = digitoVerificador(d + dv1, 11);
        return "" + dv1 + dv2;
    }

    /**
     * Calcula os dois dígitos verificadores do CNPJ (módulo 11) a partir dos
     * 12 primeiros dígitos. Ex.: "112223330001" devolve "81".
     */
    public static String digitosVerificadoresCnpj(String base) {
        String d = exigirDigitos(base, 12, "A base do CNPJ");
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int dv1 = digitoCnpj(d, pesos1);
        int dv2 = digitoCnpj(d + dv1, pesos2);
        return "" + dv1 + dv2;
    }

    public static boolean emailValido(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    public static boolean ufValida(String uf) {
        return uf != null && UFS.contains(uf);
    }

    private static int digitoVerificador(String base, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += (base.charAt(i) - '0') * (pesoInicial - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    private static int digitoCnpj(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static String exigirDigitos(String texto, int tamanho, String campo) {
        String d = Formatador.somenteDigitos(texto);
        if (d.length() != tamanho) {
            throw new IllegalArgumentException(campo + " deve ter " + tamanho + " dígitos.");
        }
        return d;
    }

    private static boolean todosIguais(String d) {
        return d.chars().allMatch(c -> c == d.charAt(0));
    }
}
