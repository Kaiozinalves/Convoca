package com.esports.domain;

import com.convoca.framework.domain.PerfilGrupo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "configuracoes_esports")
@Getter
@Setter
public class ConfiguracaoEsports extends PerfilGrupo {

    @NotBlank
    @Column(nullable = false)
    private String jogo;

    @DecimalMin("0.00")
    @Column(name = "valor_inscricao", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorInscricao = BigDecimal.ZERO;

    @Min(2)
    @Column(name = "quantidade_equipes", nullable = false)
    private Integer quantidadeEquipes = 2;
}
