package br.com.pedidoemdia.controller;

import br.com.pedidoemdia.dto.DadosCliente;
import br.com.pedidoemdia.dto.Respostas.ClienteResposta;
import br.com.pedidoemdia.dto.Respostas.PedidoResumo;
import br.com.pedidoemdia.service.ClienteService;
import br.com.pedidoemdia.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService service;
    private final PedidoService pedidoService;

    public ClienteController(ClienteService service, PedidoService pedidoService) {
        this.service = service;
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResposta cadastrar(@RequestBody DadosCliente dados) {
        return ClienteResposta.de(service.cadastrar(dados));
    }

    @GetMapping
    public List<ClienteResposta> listar(@RequestParam(required = false) String nome) {
        return service.listar(nome).stream().map(ClienteResposta::de).toList();
    }

    @GetMapping("/{id}")
    public ClienteResposta consultar(@PathVariable Long id) {
        return ClienteResposta.de(service.consultar(id));
    }

    @GetMapping("/{id}/pedidos")
    public List<PedidoResumo> pedidos(@PathVariable Long id) {
        return pedidoService.pedidosDoCliente(id);
    }
}
