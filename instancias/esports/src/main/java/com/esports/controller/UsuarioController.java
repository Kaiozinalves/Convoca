package com.esports.controller;

import com.esports.dto.request.LoginRequestDTO;
import com.esports.dto.request.UsuarioCadastroRequestDTO;
import com.esports.dto.response.UsuarioResponseDTO;
import com.esports.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponseDTO cadastrar(@Valid @RequestBody UsuarioCadastroRequestDTO request) {
        return usuarioService.cadastrar(request);
    }

    @PostMapping("/login")
    public UsuarioResponseDTO autenticar(@Valid @RequestBody LoginRequestDTO request) {
        return usuarioService.autenticar(request);
    }

    @GetMapping("/{id}")
    public UsuarioResponseDTO buscar(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }
}
