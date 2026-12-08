package com.esports.controller;

import com.esports.dto.request.AcaoUsuarioRequestDTO;
import com.esports.dto.response.PagamentoResponseDTO;
import com.esports.service.PagamentoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @GetMapping("/eventos/{eventoId}/pagamentos")
    public List<PagamentoResponseDTO> listarDoEvento(@PathVariable Long eventoId,
                                                      @RequestParam Long usuarioId) {
        return pagamentoService.listarDoEvento(eventoId, usuarioId);
    }

    @GetMapping("/usuarios/{usuarioId}/pagamentos")
    public List<PagamentoResponseDTO> listarDoUsuario(@PathVariable Long usuarioId) {
        return pagamentoService.listarDoUsuario(usuarioId);
    }

    @PostMapping("/pagamentos/{pagamentoId}/confirmar")
    public PagamentoResponseDTO confirmarRecebimento(@PathVariable Long pagamentoId,
                                                      @Valid @RequestBody AcaoUsuarioRequestDTO request) {
        return pagamentoService.confirmarRecebimento(pagamentoId, request.usuarioId());
    }
}
