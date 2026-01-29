package com.assembleia.api.sessao.infrastructure;

import com.assembleia.api.sessao.domain.SessaoVotacao;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessaoVotacaoRepository extends JpaRepository<SessaoVotacao, Long> {

    Optional<SessaoVotacao> findByPautaId(Long pautaId);

    List<SessaoVotacao> findByEncerradaEmIsNullAndEncerraEmBefore(OffsetDateTime now);
}
