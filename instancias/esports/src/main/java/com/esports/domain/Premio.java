package com.esports.domain;

import com.convoca.framework.domain.Evento;
import com.convoca.framework.domain.Participante;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "premios_esports", uniqueConstraints = @UniqueConstraint(
        name = "uk_premio_evento_vencedor", columnNames = {"evento_id", "vencedor_id"}))
@Getter
@Setter
public class Premio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vencedor_id", nullable = false)
    private Participante vencedor;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPremio status = StatusPremio.PENDENTE;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime pagoEm;

    public void marcarComoPago() {
        if (status != StatusPremio.PAGO) {
            status = StatusPremio.PAGO;
            pagoEm = LocalDateTime.now();
        }
    }
}
