package br.com.pedidoemdia.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamentos")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormaPagamento forma;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPagamento tipo;

    @Column(nullable = false)
    private LocalDateTime dataPagamento;

    @Column(nullable = false, length = 80)
    private String recebidoPor;

    @Column(length = 255)
    private String observacao;

    protected Pagamento() {
    }

    Pagamento(Pedido pedido, BigDecimal valor, FormaPagamento forma, TipoPagamento tipo,
              String recebidoPor, String observacao) {
        this.pedido = pedido;
        this.valor = Dinheiro.de(valor);
        this.forma = forma;
        this.tipo = tipo;
        this.recebidoPor = recebidoPor;
        this.observacao = Validacao.opcional(observacao, "Observação", 255);
        this.dataPagamento = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public BigDecimal getValor() { return valor; }
    public FormaPagamento getForma() { return forma; }
    public TipoPagamento getTipo() { return tipo; }
    public LocalDateTime getDataPagamento() { return dataPagamento; }
    public String getRecebidoPor() { return recebidoPor; }
    public String getObservacao() { return observacao; }
}
