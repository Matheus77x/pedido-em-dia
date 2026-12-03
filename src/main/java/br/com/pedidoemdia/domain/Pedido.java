package br.com.pedidoemdia.domain;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.*;
import java.util.*;
@Entity
@Table(name="pedidos")
public class Pedido {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String cliente;
    @Column(nullable=false) private String contato;
    @Column(nullable=false) private String produto;
    @Column(nullable=false) private Integer quantidade;
    @Column(nullable=false) private String personalizacao;
    @Column(nullable=false) private LocalDate dataEntrega;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Situacao situacao;
    @Column(nullable=false) private LocalDateTime criadoEm;
    @Column(nullable=false) private LocalDateTime atualizadoEm;
    @OneToMany(mappedBy="pedido", cascade=CascadeType.ALL)
    @OrderBy("id ASC") @JsonIgnore private List<HistoricoAlteracao> historico=new ArrayList<>();
    protected Pedido() {}
    public Pedido(DadosPedido dados) {
        dados.validar(); aplicar(dados); situacao=Situacao.RECEBIDO;
        criadoEm=LocalDateTime.now(); atualizadoEm=criadoEm;
    }
    private void aplicar(DadosPedido dados) {
        this.cliente=dados.cliente();
        this.contato=dados.contato();
        this.produto=dados.produto();
        this.quantidade=dados.quantidade();
        this.personalizacao=dados.personalizacao();
        this.dataEntrega=dados.dataEntrega();
    }
    public void alterarDetalhes(DadosPedido dados) {
        if(situacao!=Situacao.RECEBIDO) throw new IllegalStateException("Detalhes só podem ser editados antes da produção.");
        dados.validar();
        registrar("cliente", cliente, dados.cliente());
        registrar("contato", contato, dados.contato());
        registrar("produto", produto, dados.produto());
        registrar("quantidade", quantidade, dados.quantidade());
        registrar("personalizacao", personalizacao, dados.personalizacao());
        registrar("dataEntrega", dataEntrega, dados.dataEntrega());
        aplicar(dados); atualizadoEm=LocalDateTime.now();
    }
    public void avancarSituacao(Situacao nova) {
        if(nova==null || nova.ordinal()!=situacao.ordinal()+1)
            throw new IllegalStateException("Só é permitido avançar para a próxima situação.");
        registrar("situacao", situacao, nova); situacao=nova; atualizadoEm=LocalDateTime.now();
    }
    private void registrar(String campo, Object anterior, Object novo) {
        if(!Objects.equals(anterior, novo)) historico.add(new HistoricoAlteracao(this,campo,anterior,novo));
    }
    @JsonIgnore public List<HistoricoAlteracao> getHistorico(){return List.copyOf(historico);}
    public Long getId() {return id;}
    public String getCliente() {return cliente;}
    public String getContato() {return contato;}
    public String getProduto() {return produto;}
    public Integer getQuantidade() {return quantidade;}
    public String getPersonalizacao() {return personalizacao;}
    public LocalDate getDataEntrega() {return dataEntrega;}
    public Situacao getSituacao() {return situacao;}
    public LocalDateTime getCriadoEm() {return criadoEm;}
    public LocalDateTime getAtualizadoEm() {return atualizadoEm;}
}
