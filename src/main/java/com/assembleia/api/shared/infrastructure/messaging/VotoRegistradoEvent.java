package com.assembleia.api.shared.infrastructure.messaging;

import java.time.OffsetDateTime;

public record VotoRegistradoEvent(
        Long pautaId,
        Long votoId,
        String associadoId,
        String cpf,
        String valor,
        OffsetDateTime criadoEm
) {
}
