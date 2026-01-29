package com.assembleia.api.pauta.infrastructure;

import com.assembleia.api.pauta.domain.Pauta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PautaRepository extends JpaRepository<Pauta, Long> {
}
