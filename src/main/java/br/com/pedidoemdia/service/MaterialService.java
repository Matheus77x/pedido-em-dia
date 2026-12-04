package br.com.pedidoemdia.service;

import br.com.pedidoemdia.domain.Material;
import br.com.pedidoemdia.domain.RegraNegocioException;
import br.com.pedidoemdia.dto.DadosMaterial;
import br.com.pedidoemdia.dto.MovimentoEstoque;
import br.com.pedidoemdia.repository.MaterialRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MaterialService {

    private final MaterialRepository repository;

    public MaterialService(MaterialRepository repository) {
        this.repository = repository;
    }

    public Material cadastrar(DadosMaterial dados) {
        if (dados.nome() != null && repository.existsByNomeIgnoreCase(dados.nome().trim())) {
            throw new RegraNegocioException("Material já cadastrado: " + dados.nome().trim() + ".");
        }
        return repository.save(new Material(dados.nome(), dados.unidade(), dados.quantidadeEstoque(),
                dados.estoqueMinimo(), dados.custoUnitario()));
    }

    @Transactional(readOnly = true)
    public List<Material> listar(boolean somenteAbaixoDoMinimo) {
        return repository.findAll().stream()
                .filter(m -> !somenteAbaixoDoMinimo || m.abaixoDoMinimo())
                .toList();
    }

    @Transactional(readOnly = true)
    public Material consultar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Material não encontrado: " + id + "."));
    }

    public Material movimentar(Long id, MovimentoEstoque movimento) {
        Material material = consultar(id);
        String tipo = movimento.tipo() == null ? "" : movimento.tipo().trim().toUpperCase();
        switch (tipo) {
            case "ENTRADA" -> material.registrarEntrada(movimento.quantidade());
            case "SAIDA" -> material.registrarSaida(movimento.quantidade());
            default -> throw new IllegalArgumentException("Tipo de movimento deve ser ENTRADA ou SAIDA.");
        }
        return material;
    }

    @Transactional(readOnly = true)
    public List<Material> buscarTodos(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream().distinct().map(this::consultar).toList();
    }
}
