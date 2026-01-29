package com.assembleia.api.sessao.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import java.time.OffsetDateTime;

public record SessaoCreateRequest(
        @Schema(example = "5")
        @Min(1)
        Integer duracaoMinutos,
        @Schema(example = "10")
        Long id,
        @Schema(example = "1")
        Long pautaId,
        @Schema(example = "2026-01-29T10:15:30Z")
        OffsetDateTime abertaEm,
        @Schema(example = "2026-01-29T10:16:30Z")
        OffsetDateTime encerraEm,
        @Schema(example = "2026-01-29T10:16:31Z")
        OffsetDateTime encerradaEm,
        @Schema(example = "true")
        Boolean aberta
) {
}
