package com.esports.hotspot;

import com.convoca.framework.domain.CheckIn;
import com.convoca.framework.domain.Evento;
import com.convoca.framework.domain.Pagamento;
import com.convoca.framework.domain.enums.StatusPagamento;
import com.convoca.framework.hotspot.PoliticaCobranca;
import com.esports.domain.ConfiguracaoEsports;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Component
public class InscricaoComPremio implements PoliticaCobranca {

    @Override
    public List<Pagamento> gerarCobrancas(Evento evento, List<CheckIn> confirmados) {
        BigDecimal valor = valorInscricao(evento);

        if (confirmados.isEmpty() || valor.signum() <= 0) {
            return List.of();
        }

        LocalDateTime agora = LocalDateTime.now();
        List<Pagamento> cobrancas = new ArrayList<>();
        for (CheckIn checkIn : confirmados) {
            Pagamento pagamento = new Pagamento();
            pagamento.setEvento(evento);
            pagamento.setUsuario(checkIn.getUsuario());
            pagamento.setValor(valor);
            pagamento.setStatus(StatusPagamento.PENDENTE);
            pagamento.setCriadoEm(agora);
            cobrancas.add(pagamento);
        }
        return cobrancas;
    }

    private BigDecimal valorInscricao(Evento evento) {
        if (evento.getGrupo().getPerfil() instanceof ConfiguracaoEsports configuracao
                && configuracao.getValorInscricao() != null) {
            return configuracao.getValorInscricao();
        }
        return BigDecimal.ZERO;
    }
}
