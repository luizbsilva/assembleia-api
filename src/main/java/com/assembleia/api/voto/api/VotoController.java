package com.assembleia.api.voto.api;

import com.assembleia.api.shared.api.ApiResponse;
import com.assembleia.api.shared.api.Links;
import com.assembleia.api.voto.application.VotoService;
import com.assembleia.api.voto.domain.Voto;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("${app.api.base-path}/pautas/{pautaId}")
public class VotoController {

    private final VotoService votoService;

    public VotoController(VotoService votoService) {
        this.votoService = votoService;
    }

    @Operation(summary = "Registrar voto")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Voto registrado")
    @PostMapping("/votos")
    public ResponseEntity<ApiResponse<VotoResponse>> votar(
            @PathVariable Long pautaId,
            @Valid @RequestBody VotoCreateRequest request) {
        Voto voto = votoService.registrarVoto(pautaId, request);
        VotoResponse response = toResponse(voto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(voto.getId()).toUri();
        return ResponseEntity.created(location).body(new ApiResponse<>(response, null, new Links(location.toString(), null, null)));
    }

    @Operation(summary = "Consultar resultado da pauta")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resultado consultado")
    @GetMapping("/resultado")
    public ResponseEntity<ApiResponse<ResultadoResponse>> resultado(@PathVariable Long pautaId) {
        ResultadoResponse response = votoService.resultado(pautaId);
        String self = ServletUriComponentsBuilder.fromCurrentRequest().toUriString();
        return ResponseEntity.ok(new ApiResponse<>(response, null, new Links(self, null, null)));
    }

    private VotoResponse toResponse(Voto voto) {
        return new VotoResponse(
                voto.getId(),
                voto.getPauta().getId(),
                voto.getAssociadoId(),
                voto.getCpf(),
                voto.getValor(),
                voto.getCriadoEm()
        );
    }
}
