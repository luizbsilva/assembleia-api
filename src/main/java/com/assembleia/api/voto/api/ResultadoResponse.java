package com.assembleia.api.voto.api;

import io.swagger.v3.oas.annotations.media.Schema;

public record ResultadoResponse(
        @Schema(example = "1")
        Long pautaId,
        @Schema(example = "10")
        long totalSim,
        @Schema(example = "5")
        long totalNao,
        @Schema(example = "15")
        long total,
        @Schema(example = "ABERTA")
        ResultadoStatus status
) {
}
