package br.com.ekram.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários das máscaras de CPF, CNPJ, telefone, CEP e moeda.
 */
public class FormatadorTest {

    @Test
    public void somenteDigitosRemoveAMascara() {
        assertEquals("52998224725", Formatador.somenteDigitos("529.982.247-25"));
    }

    @Test
    public void somenteDigitosDeNuloDevolveTextoVazio() {
        assertEquals("", Formatador.somenteDigitos(null));
    }

    @Test
    public void formataCpf() {
        assertEquals("529.982.247-25", Formatador.cpf("52998224725"));
    }

    @Test
    public void cpfIncompletoFicaSemMascara() {
        assertEquals("123", Formatador.cpf("123"));
    }

    @Test
    public void formataCnpj() {
        assertEquals("11.222.333/0001-81", Formatador.cnpj("11222333000181"));
    }

    @Test
    public void formataCelularEFixo() {
        assertEquals("(11) 98765-4321", Formatador.telefone("11987654321"));
        assertEquals("(11) 3456-7890", Formatador.telefone("1134567890"));
    }

    @Test
    public void formataCep() {
        assertEquals("01310-100", Formatador.cep("01310100"));
    }

    @Test
    public void formataMoedaEmReais() {
        // o Java separa "R$" do número com espaço não separável ( ); trocamos por espaço comum
        assertEquals("R$ 1.234,50", Formatador.moeda(new BigDecimal("1234.5")).replace(' ', ' '));
        assertEquals("R$ 0,00", Formatador.moeda(null).replace(' ', ' '));
    }
}
