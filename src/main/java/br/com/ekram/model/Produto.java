package br.com.ekram.model;

import java.math.BigDecimal;

/**
 * Produto do estoque.
 *
 * Refatorações em relação ao desktop:
 *  - quantidade passou de String para int (Primitive Obsession / tipo incorreto);
 *  - valor passou de double para BigDecimal (dinheiro não deve usar ponto flutuante);
 *  - idFornecedor passou de int "0 = sem fornecedor" para Integer nulo;
 *  - o construtor de 14 parâmetros (Long Parameter List) foi substituído pelo padrão Builder.
 */
public class Produto implements Entidade {

    private int id;
    private String nome;
    private String fabricante;
    private String descricao;
    private String categoria;
    private String ncm;
    private int quantidade;
    private BigDecimal valor = BigDecimal.ZERO;
    private double pesoBruto;
    private double pesoLiquido;
    private double largura;
    private double altura;
    private String observacoes;
    private Integer idFornecedor;

    public Produto() {
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Valor total deste item em estoque (quantidade x valor unitário). */
    public BigDecimal getValorEmEstoque() {
        return valor.multiply(BigDecimal.valueOf(quantidade));
    }

    public boolean possuiFornecedor() {
        return idFornecedor != null && idFornecedor > 0;
    }

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getFabricante() { return fabricante; }
    public void setFabricante(String fabricante) { this.fabricante = fabricante; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getNcm() { return ncm; }
    public void setNcm(String ncm) { this.ncm = ncm; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor == null ? BigDecimal.ZERO : valor; }

    public double getPesoBruto() { return pesoBruto; }
    public void setPesoBruto(double pesoBruto) { this.pesoBruto = pesoBruto; }

    public double getPesoLiquido() { return pesoLiquido; }
    public void setPesoLiquido(double pesoLiquido) { this.pesoLiquido = pesoLiquido; }

    public double getLargura() { return largura; }
    public void setLargura(double largura) { this.largura = largura; }

    public double getAltura() { return altura; }
    public void setAltura(double altura) { this.altura = altura; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public Integer getIdFornecedor() { return idFornecedor; }
    public void setIdFornecedor(Integer idFornecedor) { this.idFornecedor = idFornecedor; }

    @Override
    public String toString() {
        return "Produto[" + id + "] " + nome;
    }

    /** Padrão de projeto Builder: cria produtos de forma legível, sem construtor gigante. */
    public static class Builder {

        private final Produto p = new Produto();

        public Builder id(int v) { p.setId(v); return this; }
        public Builder nome(String v) { p.setNome(v); return this; }
        public Builder fabricante(String v) { p.setFabricante(v); return this; }
        public Builder descricao(String v) { p.setDescricao(v); return this; }
        public Builder categoria(String v) { p.setCategoria(v); return this; }
        public Builder ncm(String v) { p.setNcm(v); return this; }
        public Builder quantidade(int v) { p.setQuantidade(v); return this; }
        public Builder valor(BigDecimal v) { p.setValor(v); return this; }
        public Builder valor(String v) { p.setValor(new BigDecimal(v)); return this; }
        public Builder pesoBruto(double v) { p.setPesoBruto(v); return this; }
        public Builder pesoLiquido(double v) { p.setPesoLiquido(v); return this; }
        public Builder largura(double v) { p.setLargura(v); return this; }
        public Builder altura(double v) { p.setAltura(v); return this; }
        public Builder observacoes(String v) { p.setObservacoes(v); return this; }
        public Builder idFornecedor(Integer v) { p.setIdFornecedor(v); return this; }

        public Produto build() {
            return p;
        }
    }
}
