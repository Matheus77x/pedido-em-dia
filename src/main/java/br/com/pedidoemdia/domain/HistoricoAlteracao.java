package br.com.pedidoemdia.domain;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
@Entity
@Table(name="historico_alteracoes")
public class HistoricoAlteracao {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="pedido_id", nullable=false)
    @JsonIgnore private Pedido pedido;
    @Column(nullable=false) private LocalDateTime dataAlteracao;
    @Column(nullable=false) private String campo;
    @Column(nullable=false) private String valorAnterior;
    @Column(nullable=false) private String valorNovo;
    protected HistoricoAlteracao() {}
    public HistoricoAlteracao(Pedido pedido, String campo, Object anterior, Object novo) {
        this.pedido=pedido; this.campo=campo; this.valorAnterior=String.valueOf(anterior);
        this.valorNovo=String.valueOf(novo); this.dataAlteracao=LocalDateTime.now();
    }
    public Long getId(){return id;}
    public LocalDateTime getDataAlteracao(){return dataAlteracao;}
    public String getCampo(){return campo;}
    public String getValorAnterior(){return valorAnterior;}
    public String getValorNovo(){return valorNovo;}
}
