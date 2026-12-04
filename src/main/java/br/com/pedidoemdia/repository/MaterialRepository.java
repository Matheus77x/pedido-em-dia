package br.com.pedidoemdia.repository;

import br.com.pedidoemdia.domain.Material;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    boolean existsByNomeIgnoreCase(String nome);
}
