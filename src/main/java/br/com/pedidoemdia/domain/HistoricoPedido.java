package br.com.pedidoemdia.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historico_pedido")
public class HistoricoPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoEvento tipo;

    @Column(nullable = false, length = 60)
    private String campo;

    @Column(length = 1000)
    private String valorAnterior;

    @Column(length = 1000)
    private String valorNovo;

    @Column(nullable = false, length = 255)
    private String descricao;

    @Column(nullable = false, length = 80)
    private String responsavel;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    protected HistoricoPedido() {
    }

    HistoricoPedido(Pedido pedido, TipoEvento tipo, String campo, Object anterior, Object novo,
                    String descricao, String responsavel) {
        this.pedido = pedido;
        this.tipo = tipo;
        this.campo = campo;
        this.valorAnterior = anterior == null ? null : String.valueOf(anterior);
        this.valorNovo = novo == null ? null : String.valueOf(novo);
        this.descricao = descricao;
        this.responsavel = responsavel;
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public TipoEvento getTipo() { return tipo; }
    public String getCampo() { return campo; }
    public String getValorAnterior() { return valorAnterior; }
    public String getValorNovo() { return valorNovo; }
    public String getDescricao() { return descricao; }
    public String getResponsavel() { return responsavel; }
    public LocalDateTime getDataHora() { return dataHora; }
}
