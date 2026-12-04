package br.com.pedidoemdia.repository;

import br.com.pedidoemdia.domain.Pedido;
import br.com.pedidoemdia.domain.Situacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    long countByDataEntregaAndSituacaoNotIn(LocalDate dataEntrega, Collection<Situacao> encerradas);

    List<Pedido> findByDataEntregaBetweenOrderByDataEntregaAsc(LocalDate inicio, LocalDate fim);

    List<Pedido> findByClienteIdOrderByDataEntregaDesc(Long clienteId);
}
