package com.assembleia.api.voto.api;

import com.assembleia.api.voto.domain.VotoValor;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record VotoResponse(
        @Schema(example = "100")
        Long id,
        @Schema(example = "1")
        Long pautaId,
        @Schema(example = "associado-123")
        String associadoId,
        @Schema(example = "12345678901")
        String cpf,
        @Schema(example = "SIM")
        VotoValor valor,
        @Schema(example = "2026-01-29T10:15:30Z")
        OffsetDateTime criadoEm
) {
}
