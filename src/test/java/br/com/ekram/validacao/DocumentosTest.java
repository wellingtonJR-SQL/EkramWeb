package br.com.ekram.validacao;

import static br.com.ekram.apoio.DadosDeTeste.CNPJ_VALIDO;
import static br.com.ekram.apoio.DadosDeTeste.CNPJ_VALIDO_2;
import static br.com.ekram.apoio.DadosDeTeste.CPF_VALIDO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Testes unitários de Documentos: cálculo dos dígitos verificadores (módulo 11)
 * e validação de CPF, CNPJ, e-mail e UF.
 */
public class DocumentosTest {

    // ── Cálculo dos dígitos verificadores ───────────────────────────────────

    @Test
    public void calculaDigitosVerificadoresDoCpf() {
        assertEquals("25", Documentos.digitosVerificadoresCpf("529982247"));
        assertEquals("35", Documentos.digitosVerificadoresCpf("111444777"));
    }

    @Test
    public void calculoDoCpfIgnoraAMascara() {
        assertEquals("25", Documentos.digitosVerificadoresCpf("529.982.247"));
    }

    @Test
    public void calculoDoCpfExigeNoveDigitos() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> Documentos.digitosVerificadoresCpf("12345"));
        assertEquals("A base do CPF deve ter 9 dígitos.", erro.getMessage());
    }

    @Test
    public void calculaDigitosVerificadoresDoCnpj() {
        assertEquals("81", Documentos.digitosVerificadoresCnpj("112223330001"));
        assertEquals("10", Documentos.digitosVerificadoresCnpj("457231740001"));
    }

    @Test
    public void calculoDoCnpjExigeDozeDigitos() {
        assertThrows(IllegalArgumentException.class, () -> Documentos.digitosVerificadoresCnpj("1122233300"));
    }

    // ── CPF ─────────────────────────────────────────────────────────────────

    @Test
    public void cpfValidoComOuSemMascara() {
        assertTrue(Documentos.cpfValido(CPF_VALIDO));
        assertTrue(Documentos.cpfValido("52998224725"));
    }

    @Test
    public void cpfComDigitoErradoEInvalido() {
        assertFalse(Documentos.cpfValido("529.982.247-24"));
    }

    @Test
    public void cpfComTodosOsDigitosIguaisEInvalido() {
        assertFalse(Documentos.cpfValido("111.111.111-11"));
    }

    @Test
    public void cpfIncompletoOuNuloEInvalido() {
        assertFalse(Documentos.cpfValido("123"));
        assertFalse(Documentos.cpfValido(null));
    }

    // ── CNPJ, e-mail e UF ───────────────────────────────────────────────────

    @Test
    public void cnpjValidoEInvalido() {
        assertTrue(Documentos.cnpjValido(CNPJ_VALIDO));
        assertTrue(Documentos.cnpjValido(CNPJ_VALIDO_2));
        assertFalse(Documentos.cnpjValido("11.222.333/0001-80"));
        assertFalse(Documentos.cnpjValido("00.000.000/0000-00"));
    }

    @Test
    public void validaEmail() {
        assertTrue(Documentos.emailValido("contato@ekram.com.br"));
        assertFalse(Documentos.emailValido("contato@"));
        assertFalse(Documentos.emailValido(null));
    }

    @Test
    public void validaUf() {
        assertTrue(Documentos.ufValida("SP"));
        assertFalse(Documentos.ufValida("XX"));
        // a UF chega em maiúsculas porque o NormalizadorCadastro converte antes de validar
        assertFalse(Documentos.ufValida("sp"));
    }
}
