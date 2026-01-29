package com.assembleia.api.pauta.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record PautaCreateRequest(
        @Schema(example = "Aprovacao de orcamento 2026")
        @NotBlank
        @Size(max = 120)
        String titulo,
        @Schema(example = "Votacao para aprovar o orcamento anual")
        @Size(max = 400)
        String descricao,
        @Schema(example = "1")
        Long id,
        @Schema(example = "2026-01-29T10:15:30Z")
        OffsetDateTime criadaEm
) {
}
