package br.com.pedidoemdia.controller;

import br.com.pedidoemdia.dto.DadosMaterial;
import br.com.pedidoemdia.dto.MovimentoEstoque;
import br.com.pedidoemdia.dto.Respostas.MaterialResposta;
import br.com.pedidoemdia.service.MaterialService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/materiais")
public class MaterialController {

    private final MaterialService service;

    public MaterialController(MaterialService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialResposta cadastrar(@RequestBody DadosMaterial dados) {
        return MaterialResposta.de(service.cadastrar(dados));
    }

    @GetMapping
    public List<MaterialResposta> listar(@RequestParam(defaultValue = "false") boolean abaixoDoMinimo) {
        return service.listar(abaixoDoMinimo).stream().map(MaterialResposta::de).toList();
    }

    @PostMapping("/{id}/movimentos")
    public MaterialResposta movimentar(@PathVariable Long id, @RequestBody MovimentoEstoque movimento) {
        return MaterialResposta.de(service.movimentar(id, movimento));
    }
}
