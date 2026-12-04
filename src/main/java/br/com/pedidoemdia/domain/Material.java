package br.com.pedidoemdia.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "materiais")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String nome;

    @Column(nullable = false, length = 20)
    private String unidade;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantidadeEstoque;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal estoqueMinimo;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal custoUnitario;

    protected Material() {
    }

    public Material(String nome, String unidade, BigDecimal estoqueInicial,
                    BigDecimal estoqueMinimo, BigDecimal custoUnitario) {
        this.nome = Validacao.texto(nome, "Nome do material", 120);
        this.unidade = Validacao.texto(unidade, "Unidade", 20);
        this.quantidadeEstoque = naoNegativo(estoqueInicial, "Estoque inicial");
        this.estoqueMinimo = naoNegativo(estoqueMinimo, "Estoque mínimo");
        this.custoUnitario = naoNegativo(custoUnitario, "Custo unitário");
    }

    public void registrarEntrada(BigDecimal quantidade) {
        if (!Dinheiro.positivo(quantidade)) {
            throw new IllegalArgumentException("A quantidade de entrada deve ser maior que zero.");
        }
        quantidadeEstoque = Dinheiro.de(quantidadeEstoque.add(quantidade));
    }

    public void registrarSaida(BigDecimal quantidade) {
        if (!Dinheiro.positivo(quantidade)) {
            throw new IllegalArgumentException("A quantidade de saída deve ser maior que zero.");
        }
        if (quantidade.compareTo(quantidadeEstoque) > 0) {
            throw new RegraNegocioException("Estoque insuficiente de " + nome + ".");
        }
        quantidadeEstoque = Dinheiro.de(quantidadeEstoque.subtract(quantidade));
    }

    public void atualizarCusto(BigDecimal novoCusto) {
        this.custoUnitario = naoNegativo(novoCusto, "Custo unitário");
    }

    public boolean disponivel() {
        return quantidadeEstoque.signum() > 0;
    }

    public boolean abaixoDoMinimo() {
        return quantidadeEstoque.compareTo(estoqueMinimo) <= 0;
    }

    private static BigDecimal naoNegativo(BigDecimal valor, String campo) {
        if (valor != null && valor.signum() < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativo.");
        }
        return Dinheiro.de(valor);
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getUnidade() { return unidade; }
    public BigDecimal getQuantidadeEstoque() { return quantidadeEstoque; }
    public BigDecimal getEstoqueMinimo() { return estoqueMinimo; }
    public BigDecimal getCustoUnitario() { return custoUnitario; }
}
