package com.assembleia.api.voto.api;

import com.assembleia.api.voto.domain.VotoValor;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record VotoCreateRequest(
        @Schema(example = "associado-123")
        @NotBlank
        @Size(max = 60)
        String associadoId,
        @Schema(example = "12345678901")
        @NotBlank
        @Pattern(regexp = "\\d{11}")
        String cpf,
        @Schema(example = "SIM")
        @NotNull
        VotoValor valor,
        @Schema(example = "100")
        Long id,
        @Schema(example = "1")
        Long pautaId,
        @Schema(example = "2026-01-29T10:15:30Z")
        OffsetDateTime criadoEm
) {
}
