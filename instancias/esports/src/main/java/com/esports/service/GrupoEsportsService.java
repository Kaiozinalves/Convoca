package com.esports.service;

import com.convoca.framework.domain.Grupo;
import com.convoca.framework.exception.AcessoNegadoException;
import com.convoca.framework.exception.CodigoConviteInvalidoException;
import com.convoca.framework.exception.RecursoNaoEncontradoException;
import com.convoca.framework.repository.GrupoRepository;
import com.convoca.framework.service.ServicoGrupo;
import com.esports.domain.ConfiguracaoEsports;
import com.esports.domain.PerfilGamer;
import com.esports.domain.RankCompetitivo;
import com.esports.dto.request.EntrarGrupoRequestDTO;
import com.esports.dto.request.GrupoCriacaoRequestDTO;
import com.esports.dto.response.GrupoResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class GrupoEsportsService {

    private final GrupoRepository grupoRepository;
    private final ServicoGrupo servicoGrupo;

    public GrupoEsportsService(GrupoRepository grupoRepository, ServicoGrupo servicoGrupo) {
        this.grupoRepository = grupoRepository;
        this.servicoGrupo = servicoGrupo;
    }

    @Transactional
    public GrupoResponseDTO criar(GrupoCriacaoRequestDTO request) {
        Grupo grupo = new Grupo();
        grupo.setNome(request.nome().trim());

        ConfiguracaoEsports configuracao = new ConfiguracaoEsports();
        configuracao.setJogo(request.jogo().trim());
        configuracao.setValorInscricao(request.valorInscricao() == null
                ? BigDecimal.ZERO : request.valorInscricao());
        configuracao.setQuantidadeEquipes(request.quantidadeEquipes() == null
                ? 2 : request.quantidadeEquipes());
        grupo.setPerfil(configuracao);

        PerfilGamer perfilFundador = criarPerfil(request.nicknameFundador(), request.rankFundador());
        Grupo salvo = servicoGrupo.criarGrupo(grupo, request.fundadorId(), perfilFundador);
        return paraResponse(salvo);
    }

    @Transactional
    public GrupoResponseDTO entrar(EntrarGrupoRequestDTO request) {
        String codigo = request.codigoConvite().trim().toUpperCase(Locale.ROOT);
        Grupo grupo = grupoRepository.findByCodigoConvite(codigo)
                .orElseThrow(CodigoConviteInvalidoException::new);

        PerfilGamer perfil = criarPerfil(request.nickname(), request.rank());
        servicoGrupo.EntrarNoGrupo(request.usuarioId(), codigo, perfil);
        return paraResponse(grupo);
    }

    @Transactional(readOnly = true)
    public GrupoResponseDTO buscar(Long grupoId, Long usuarioId) {
        Grupo grupo = carregar(grupoId);
        if (usuarioId == null) {
            throw new AcessoNegadoException("Informe o usuário que está acessando o grupo.");
        }
        servicoGrupo.exigirParticipante(usuarioId, grupo);
        return paraResponse(grupo);
    }

    @Transactional(readOnly = true)
    public List<GrupoResponseDTO> listarDoUsuario(Long usuarioId) {
        servicoGrupo.buscarUsuario(usuarioId);
        return grupoRepository.findByUsuarioId(usuarioId).stream()
                .map(this::paraResponse)
                .toList();
    }

    private Grupo carregar(Long grupoId) {
        return grupoRepository.findById(grupoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Grupo não encontrado."));
    }

    private PerfilGamer criarPerfil(String nickname, RankCompetitivo rank) {
        PerfilGamer perfil = new PerfilGamer();
        perfil.setNickname(nickname.trim());
        perfil.setRank(rank);
        return perfil;
    }

    private GrupoResponseDTO paraResponse(Grupo grupo) {
        if (grupo.getPerfil() instanceof ConfiguracaoEsports configuracao) {
            return new GrupoResponseDTO(
                    grupo.getId(), grupo.getNome(), grupo.getCodigoConvite(),
                    configuracao.getJogo(), configuracao.getValorInscricao(),
                    configuracao.getQuantidadeEquipes());
        }
        return new GrupoResponseDTO(grupo.getId(), grupo.getNome(),
                grupo.getCodigoConvite(), null, BigDecimal.ZERO, 2);
    }
}
