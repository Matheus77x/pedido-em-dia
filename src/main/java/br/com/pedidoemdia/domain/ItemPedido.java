package br.com.pedidoemdia.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "itens_pedido")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(nullable = false, length = 120)
    private String produto;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(nullable = false, length = 500)
    private String personalizacao;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorUnitario;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal custoUnitario;

    @ManyToMany
    @JoinTable(name = "item_material",
            joinColumns = @JoinColumn(name = "item_id"),
            inverseJoinColumns = @JoinColumn(name = "material_id"))
    private List<Material> materiais = new ArrayList<>();

    protected ItemPedido() {
    }

    public ItemPedido(String produto, Integer quantidade, String personalizacao,
                      BigDecimal valorUnitario, BigDecimal custoUnitario, List<Material> materiais) {
        this.produto = Validacao.texto(produto, "Produto", 120);
        this.personalizacao = Validacao.texto(personalizacao, "Personalização", 500);
        if (quantidade == null || quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        if (valorUnitario == null || valorUnitario.signum() < 0) {
            throw new IllegalArgumentException("Informe o valor unitário do produto " + this.produto + ".");
        }
        if (custoUnitario != null && custoUnitario.signum() < 0) {
            throw new IllegalArgumentException("Custo unitário não pode ser negativo.");
        }
        this.quantidade = quantidade;
        this.valorUnitario = Dinheiro.de(valorUnitario);
        this.custoUnitario = Dinheiro.de(custoUnitario);
        if (materiais != null) {
            this.materiais.addAll(materiais);
        }
    }

    void vincular(Pedido pedido) {
        this.pedido = pedido;
    }

    public BigDecimal getSubtotal() {
        return Dinheiro.de(valorUnitario.multiply(BigDecimal.valueOf(quantidade)));
    }

    public BigDecimal getCustoTotal() {
        return Dinheiro.de(custoUnitario.multiply(BigDecimal.valueOf(quantidade)));
    }

    public String resumo() {
        return quantidade + "x " + produto + " (" + personalizacao + ") R$ " + valorUnitario;
    }

    public Long getId() { return id; }
    public String getProduto() { return produto; }
    public Integer getQuantidade() { return quantidade; }
    public String getPersonalizacao() { return personalizacao; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public BigDecimal getCustoUnitario() { return custoUnitario; }
    public List<Material> getMateriais() { return List.copyOf(materiais); }
}
