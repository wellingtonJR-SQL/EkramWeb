package br.com.ekram.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários da conversão de números digitados no padrão brasileiro.
 */
public class ConversorNumericoTest {

    @Test
    public void aceitaVirgulaDecimal() {
        assertEquals(new BigDecimal("10.50"), ConversorNumerico.paraDecimal("10,50"));
    }

    @Test
    public void aceitaSeparadorDeMilharBrasileiro() {
        assertEquals(new BigDecimal("1234.56"), ConversorNumerico.paraDecimal("1.234,56"));
    }

    @Test
    public void aceitaPontoDecimal() {
        assertEquals(new BigDecimal("99.9"), ConversorNumerico.paraDecimal("99.9"));
    }

    @Test
    public void textoVazioOuNuloViraZero() {
        assertEquals(BigDecimal.ZERO, ConversorNumerico.paraDecimal("   "));
        assertEquals(BigDecimal.ZERO, ConversorNumerico.paraDecimal(null));
    }

    @Test
    public void converteInteiroIgnorandoEspacos() {
        assertEquals(15, ConversorNumerico.paraInteiro(" 15 "));
    }

    @Test
    public void textoInvalidoLancaExcecao() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> ConversorNumerico.paraDecimal("abc"));
        assertEquals("Valor numérico inválido: \"abc\"", erro.getMessage());
    }

    @Test
    public void inteiroComCasasDecimaisLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> ConversorNumerico.paraInteiro("1,5"));
    }
}
