package com.esports.hotspot;

import com.convoca.framework.domain.Avaliacao;
import com.convoca.framework.domain.Categoria;
import com.convoca.framework.domain.Evento;
import com.convoca.framework.domain.Participante;
import com.convoca.framework.domain.Reconhecimento;
import com.convoca.framework.hotspot.PoliticaReconhecimento;
import com.convoca.framework.repository.AvaliacaoRepository;
import com.convoca.framework.repository.ParticipanteRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class MvpPorMediaDeNotas implements PoliticaReconhecimento {

    private static final Categoria MVP = new Categoria("mvp-noite", "MVP da noite");

    private final AvaliacaoRepository avaliacaoRepository;
    private final ParticipanteRepository participanteRepository;

    public MvpPorMediaDeNotas(AvaliacaoRepository avaliacaoRepository,
                              ParticipanteRepository participanteRepository) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.participanteRepository = participanteRepository;
    }

    @Override
    public List<Categoria> categorias() {
        return List.of(MVP);
    }

    @Override
    public boolean exigeVotacao() {
        return false;
    }

    @Override
    public boolean exigeAvaliacao() {
        return true;
    }

    @Override
    public List<Reconhecimento> apurar(Evento evento) {
        List<Avaliacao> avaliacoes = avaliacaoRepository.findByEventoId(evento.getId());
        Map<Long, SomaNotas> notasPorUsuario = new HashMap<>();

        for (Avaliacao avaliacao : avaliacoes) {
            Long usuarioId = avaliacao.getAvaliado().getId();

            SomaNotas anterior = notasPorUsuario.getOrDefault(usuarioId, new SomaNotas(0, 0));

            notasPorUsuario.put(usuarioId,
                    new SomaNotas(anterior.total() + avaliacao.getNota(), anterior.quantidade() + 1));
        }

        double melhorMedia = notasPorUsuario.values().stream()
                .mapToDouble(SomaNotas::media)
                .max()
                .orElse(Double.NEGATIVE_INFINITY);

        if (!Double.isFinite(melhorMedia)) {
            return List.of();
        }

        List<Reconhecimento> resultados = new ArrayList<>();
        for (Map.Entry<Long, SomaNotas> entrada : notasPorUsuario.entrySet()) {
            if (Double.compare(entrada.getValue().media(), melhorMedia) != 0) {
                continue;
            }
            participanteRepository.findByUsuarioIdAndGrupoId(entrada.getKey(), evento.getGrupo().getId())
                    .ifPresent(participante -> resultados.add(criarReconhecimento(evento, participante)));
        }
        return resultados;
    }

    private Reconhecimento criarReconhecimento(Evento evento, Participante participante) {
        Reconhecimento reconhecimento = new Reconhecimento();
        reconhecimento.setEvento(evento);
        reconhecimento.setCategoria(MVP);
        reconhecimento.setVencedor(participante);
        return reconhecimento;
    }

    private record SomaNotas(long total, int quantidade) {
        private double media() {
            return (double) total / quantidade;
        }
    }
}
