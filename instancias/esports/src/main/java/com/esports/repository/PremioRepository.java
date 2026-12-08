package com.esports.repository;

import com.esports.domain.Premio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PremioRepository extends JpaRepository<Premio, Long> {
    List<Premio> findByEventoIdOrderByIdAsc(Long eventoId);

    boolean existsByEventoId(Long eventoId);
}
