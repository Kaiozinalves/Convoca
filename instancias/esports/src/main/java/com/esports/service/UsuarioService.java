package com.esports.service;

import com.convoca.framework.domain.Usuario;
import com.convoca.framework.exception.AcessoNegadoException;
import com.convoca.framework.exception.OperacaoInvalidaException;
import com.convoca.framework.exception.RecursoNaoEncontradoException;
import com.convoca.framework.repository.UsuarioRepository;
import com.esports.dto.request.UsuarioCadastroRequestDTO;
import com.esports.dto.request.LoginRequestDTO;
import com.esports.dto.response.UsuarioResponseDTO;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioCadastroRequestDTO request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmail(email)) {
            throw new OperacaoInvalidaException("Já existe um usuário cadastrado com este e-mail.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome().trim());
        usuario.setApelido(normalizarOpcional(request.apelido()));
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(request.senha()));

        return paraResponse(usuarioRepository.save(usuario));
    }

    public UsuarioResponseDTO buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
        return paraResponse(usuario);
    }

    public UsuarioResponseDTO autenticar(LoginRequestDTO request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new AcessoNegadoException("E-mail ou senha inválidos."));
        if (!passwordEncoder.matches(request.senha(), usuario.getSenha())) {
            throw new AcessoNegadoException("E-mail ou senha inválidos.");
        }
        return paraResponse(usuario);
    }

    private UsuarioResponseDTO paraResponse(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getApelido(),
                usuario.getEmail());
    }

    private String normalizarOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
