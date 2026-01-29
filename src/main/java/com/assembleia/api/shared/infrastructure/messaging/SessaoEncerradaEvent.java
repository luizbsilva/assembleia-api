package com.assembleia.api.shared.infrastructure.messaging;

import java.time.OffsetDateTime;

public record SessaoEncerradaEvent(
        Long pautaId,
        Long sessaoId,
        OffsetDateTime abertaEm,
        OffsetDateTime encerraEm,
        OffsetDateTime encerradaEm
) {
}
