package com.esports.controller;

import com.esports.dto.request.EntrarGrupoRequestDTO;
import com.esports.dto.request.GrupoCriacaoRequestDTO;
import com.esports.dto.response.GrupoResponseDTO;
import com.esports.service.GrupoEsportsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/grupos")
public class GrupoController {

    private final GrupoEsportsService grupoService;

    public GrupoController(GrupoEsportsService grupoService) {
        this.grupoService = grupoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GrupoResponseDTO criar(@Valid @RequestBody GrupoCriacaoRequestDTO request) {
        return grupoService.criar(request);
    }

    @PostMapping("/entrar")
    public GrupoResponseDTO entrar(@Valid @RequestBody EntrarGrupoRequestDTO request) {
        return grupoService.entrar(request);
    }

    @GetMapping
    public List<GrupoResponseDTO> listarDoUsuario(@RequestParam Long usuarioId) {
        return grupoService.listarDoUsuario(usuarioId);
    }

    @GetMapping("/{grupoId}")
    public GrupoResponseDTO buscar(@PathVariable Long grupoId, @RequestParam Long usuarioId) {
        return grupoService.buscar(grupoId, usuarioId);
    }
}
