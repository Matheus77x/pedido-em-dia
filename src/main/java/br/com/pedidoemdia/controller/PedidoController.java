package br.com.pedidoemdia.controller;
import br.com.pedidoemdia.domain.*;
import br.com.pedidoemdia.service.PedidoService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;
@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoService service;
    public PedidoController(PedidoService service){this.service=service;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Pedido cadastrar(@RequestBody DadosPedido dados){return service.cadastrar(dados);}
    @GetMapping public List<Pedido> listar(@RequestParam(required=false) Situacao situacao,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dataEntrega){return service.listar(situacao,dataEntrega);}
    @GetMapping("/{id}") public Pedido consultar(@PathVariable Long id){return service.consultar(id);}
    @PatchMapping("/{id}") public Pedido editar(@PathVariable Long id,@RequestBody DadosPedido dados){return service.editar(id,dados);}
    @PatchMapping("/{id}/situacao") public Pedido avancar(@PathVariable Long id,@RequestBody MudancaSituacao dados){return service.avancar(id,dados.situacao());}
    @GetMapping("/{id}/historico") public List<HistoricoAlteracao> historico(@PathVariable Long id){return service.historico(id);}
    public record MudancaSituacao(Situacao situacao){}
}
