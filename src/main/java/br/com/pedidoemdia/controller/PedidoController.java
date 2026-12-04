package br.com.pedidoemdia.controller;

import br.com.pedidoemdia.domain.Situacao;
import br.com.pedidoemdia.domain.StatusPagamento;
import br.com.pedidoemdia.domain.TipoEvento;
import br.com.pedidoemdia.dto.*;
import br.com.pedidoemdia.dto.Respostas.*;
import br.com.pedidoemdia.service.PedidoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoDetalhe cadastrar(@RequestBody DadosPedido dados) {
        return service.cadastrar(dados);
    }

    @GetMapping
    public List<PedidoResumo> listar(
            @RequestParam(required = false) Situacao situacao,
            @RequestParam(required = false) StatusPagamento statusPagamento,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataEntrega,
            @RequestParam(required = false) String cliente,
            @RequestParam(required = false) Boolean atrasados) {
        return service.listar(situacao, statusPagamento, dataEntrega, cliente, atrasados);
    }

    @GetMapping("/{id}")
    public PedidoDetalhe detalhar(@PathVariable Long id) {
        return service.detalhar(id);
    }

    @PutMapping("/{id}")
    public PedidoDetalhe editar(@PathVariable Long id, @RequestBody DadosPedido dados) {
        return service.editar(id, dados);
    }

    @PatchMapping("/{id}/situacao")
    public PedidoDetalhe mudarSituacao(@PathVariable Long id, @RequestBody MudancaSituacao dados) {
        return service.mudarSituacao(id, dados);
    }

    @PostMapping("/{id}/cancelamento")
    public PedidoDetalhe cancelar(@PathVariable Long id, @RequestBody DadosCancelamento dados) {
        return service.cancelar(id, dados);
    }

    @PostMapping("/{id}/pagamentos")
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResposta registrarPagamento(@PathVariable Long id, @RequestBody DadosPagamento dados) {
        return service.registrarPagamento(id, dados);
    }

    @GetMapping("/{id}/pagamentos")
    public List<PagamentoResposta> pagamentos(@PathVariable Long id) {
        return service.pagamentos(id);
    }

    @GetMapping("/{id}/historico")
    public List<HistoricoResposta> historico(@PathVariable Long id,
                                             @RequestParam(required = false) TipoEvento tipo) {
        return service.historico(id, tipo);
    }
}
