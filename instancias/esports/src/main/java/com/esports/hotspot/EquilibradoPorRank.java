package com.esports.hotspot;

import com.convoca.framework.domain.CheckIn;
import com.convoca.framework.domain.Equipe;
import com.convoca.framework.domain.Evento;
import com.convoca.framework.hotspot.EstrategiaFormacaoEquipes;
import com.esports.domain.ConfiguracaoEsports;
import com.esports.domain.PerfilGamer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class EquilibradoPorRank implements EstrategiaFormacaoEquipes {

    @Override
    public List<Equipe> formar(Evento evento, List<CheckIn> confirmados) {
        if (confirmados.isEmpty()) {
            return List.of();
        }

        int quantidadeEquipes = quantidadeEquipes(evento);
        List<CheckIn> ordenados = confirmados.stream()
                .sorted(Comparator.comparingInt(EquilibradoPorRank::nivelRank).reversed())
                .toList();

        List<Equipe> equipes = new ArrayList<>();
        List<List<CheckIn>> membrosPorEquipe = new ArrayList<>();
        for (int i = 0; i < quantidadeEquipes; i++) {
            Equipe equipe = new Equipe();
            equipe.setNome("Equipe " + (i + 1));
            equipes.add(equipe);
            membrosPorEquipe.add(new ArrayList<>());
        }

        for (int i = 0; i < ordenados.size(); i++) {
            int rodada = i / quantidadeEquipes;
            int posicao = i % quantidadeEquipes;
            int indiceEquipe = rodada % 2 == 0 ? posicao : quantidadeEquipes - 1 - posicao;
            membrosPorEquipe.get(indiceEquipe).add(ordenados.get(i));
        }

        for (int i = 0; i < equipes.size(); i++) {
            equipes.get(i).setMembros(membrosPorEquipe.get(i));
        }
        return equipes;
    }

    private static int quantidadeEquipes(Evento evento) {
        if (evento.getGrupo().getPerfil() instanceof ConfiguracaoEsports configuracao
                && configuracao.getQuantidadeEquipes() != null
                && configuracao.getQuantidadeEquipes() >= 2) {
            return configuracao.getQuantidadeEquipes();
        }
        return 2;
    }

    private static int nivelRank(CheckIn checkIn) {
        if (checkIn.getParticipante().getPerfil() instanceof PerfilGamer perfil
                && perfil.getRank() != null) {
            return perfil.getRank().getNivel();
        }
        return 0;
    }
}
