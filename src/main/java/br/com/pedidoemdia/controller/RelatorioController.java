package br.com.pedidoemdia.controller;

import br.com.pedidoemdia.dto.Respostas.AgendaDia;
import br.com.pedidoemdia.dto.Respostas.ResumoGeral;
import br.com.pedidoemdia.service.RelatorioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    @GetMapping("/resumo")
    public ResumoGeral resumo() {
        return service.resumo();
    }

    @GetMapping("/agenda")
    public List<AgendaDia> agenda(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return service.agenda(inicio, fim);
    }
}
