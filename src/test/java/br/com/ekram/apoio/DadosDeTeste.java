package br.com.ekram.apoio;

import br.com.ekram.model.Cliente;
import br.com.ekram.model.Endereco;
import br.com.ekram.model.Fornecedor;
import br.com.ekram.model.Produto;

/**
 * Dados de exemplo reaproveitados pelas classes de teste JUnit (Test Packages).
 *
 * Os CPFs e CNPJs são números de exemplo com dígitos verificadores válidos,
 * usados apenas para teste.
 */
public final class DadosDeTeste {

    public static final String CPF_VALIDO = "529.982.247-25";
    public static final String CPF_VALIDO_2 = "111.444.777-35";
    public static final String CNPJ_VALIDO = "11.222.333/0001-81";
    public static final String CNPJ_VALIDO_2 = "45.723.174/0001-10";

    private DadosDeTeste() {
    }

    /** Endereço digitado como o usuário faria: CEP com máscara e UF em minúsculas. */
    public static Endereco endereco() {
        return new Endereco("01310-100", "Av. Paulista, 1000", "Bela Vista", "São Paulo", "sp");
    }

    public static Cliente cliente(String nome, String cpf) {
        return new Cliente(0, nome, cpf, "12.345.678-9", "Cliente@Email.com", "(11) 98765-4321", endereco());
    }

    public static Fornecedor fornecedor(String razaoSocial, String cnpj) {
        return new Fornecedor(0, razaoSocial, "Fantasia", cnpj, "vendas@fornecedor.com", "(11) 4002-8922",
                endereco());
    }

    /** Produto simples. O valor unitário usa ponto decimal, ex.: "2.50". */
    public static Produto produto(String nome, int quantidade, String valorUnitario) {
        return Produto.builder().nome(nome).quantidade(quantidade).valor(valorUnitario).build();
    }
}
