package com.esports.domain;

import com.convoca.framework.domain.PerfilAtividade;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "perfis_gamer")
@Getter
@Setter
public class PerfilGamer extends PerfilAtividade {

    @Column(nullable = false)
    private String nickname;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RankCompetitivo rank;
}
