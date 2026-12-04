package br.com.pedidoemdia.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 40)
    private String contato;

    @Column(length = 120)
    private String email;

    @Column(nullable = false)
    private LocalDateTime cadastradoEm;

    @OneToMany(mappedBy = "cliente")
    private List<Pedido> pedidos = new ArrayList<>();

    protected Cliente() {
    }

    public Cliente(String nome, String contato, String email) {
        this.nome = Validacao.texto(nome, "Nome do cliente", 120);
        this.contato = Validacao.texto(contato, "Contato", 40);
        this.email = Validacao.opcional(email, "E-mail", 120);
        this.cadastradoEm = LocalDateTime.now();
    }

    public void atualizarDados(String nome, String email) {
        this.nome = Validacao.texto(nome, "Nome do cliente", 120);
        if (email != null && !email.isBlank()) {
            this.email = Validacao.opcional(email, "E-mail", 120);
        }
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getContato() { return contato; }
    public String getEmail() { return email; }
    public LocalDateTime getCadastradoEm() { return cadastradoEm; }
    public List<Pedido> getPedidos() { return List.copyOf(pedidos); }
}
