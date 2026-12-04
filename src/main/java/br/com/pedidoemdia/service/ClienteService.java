package br.com.pedidoemdia.service;

import br.com.pedidoemdia.domain.Cliente;
import br.com.pedidoemdia.domain.RegraNegocioException;
import br.com.pedidoemdia.dto.DadosCliente;
import br.com.pedidoemdia.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public Cliente cadastrar(DadosCliente dados) {
        String contato = dados.contato() == null ? null : dados.contato().trim();
        if (contato != null && repository.findByContato(contato).isPresent()) {
            throw new RegraNegocioException("Já existe cliente com o contato " + contato + ".");
        }
        return repository.save(new Cliente(dados.nome(), contato, dados.email()));
    }

    public Cliente localizarOuCriar(String nome, String contato, String email) {
        if (contato == null || contato.isBlank()) {
            throw new IllegalArgumentException("Contato é obrigatório.");
        }
        String chave = contato.trim();
        return repository.findByContato(chave)
                .map(c -> {
                    c.atualizarDados(nome, email);
                    return c;
                })
                .orElseGet(() -> repository.save(new Cliente(nome, chave, email)));
    }

    @Transactional(readOnly = true)
    public List<Cliente> listar(String nome) {
        if (nome == null || nome.isBlank()) {
            return repository.findAll();
        }
        return repository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome.trim());
    }

    @Transactional(readOnly = true)
    public Cliente consultar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Cliente não encontrado."));
    }
}
