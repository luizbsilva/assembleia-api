package com.assembleia.api.voto.infrastructure;

import com.assembleia.api.voto.domain.Voto;
import com.assembleia.api.voto.domain.VotoValor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VotoRepository extends JpaRepository<Voto, Long> {

    boolean existsByPautaIdAndAssociadoId(Long pautaId, String associadoId);

    long countByPautaIdAndValor(Long pautaId, VotoValor valor);

    Optional<Voto> findByPautaIdAndAssociadoId(Long pautaId, String associadoId);
}
