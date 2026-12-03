package br.com.pedidoemdia.service;

import br.com.pedidoemdia.domain.*;
import br.com.pedidoemdia.repository.PedidoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

@Service
@Transactional
public class PedidoService {

    private final PedidoRepository repository;

    public PedidoService(PedidoRepository repository) {
        this.repository = repository;
    }

    public Pedido cadastrar(DadosPedido dados) {
        return repository.save(new Pedido(dados));
    }

    @Transactional(readOnly = true)
    public List<Pedido> listar(Situacao situacao, LocalDate data) {
        return repository.findAll().stream()
                .filter(p -> situacao == null ||
                        p.getSituacao() == situacao)
                .filter(p -> data == null ||
                        data.equals(p.getDataEntrega()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Pedido consultar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido não encontrado."));
    }

    public Pedido editar(Long id, DadosPedido dados) {
        Pedido p = consultar(id);
        p.alterarDetalhes(dados);
        return repository.save(p);
    }

    public Pedido avancar(Long id, Situacao nova) {
        if (nova == null) {
            throw new IllegalArgumentException(
                    "Informe a nova situação do pedido.");
        }

        Pedido p = consultar(id);
        p.avancarSituacao(nova);

        return repository.save(p);
    }

    @Transactional(readOnly = true)
    public List<HistoricoAlteracao> historico(Long id) {
        List<HistoricoAlteracao> historico =
                new ArrayList<>(consultar(id).getHistorico());

        Collections.reverse(historico);

        return historico;
    }
}
