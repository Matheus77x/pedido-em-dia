package br.com.pedidoemdia.repository;

import br.com.pedidoemdia.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByContato(String contato);

    List<Cliente> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);
}
