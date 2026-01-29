package com.assembleia.api.sessao.api;

import com.assembleia.api.sessao.application.SessaoVotacaoService;
import com.assembleia.api.sessao.domain.SessaoVotacao;
import com.assembleia.api.shared.api.ApiResponse;
import com.assembleia.api.shared.api.Links;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("${app.api.base-path}/pautas/{pautaId}/sessao")
public class SessaoController {

    private final SessaoVotacaoService sessaoService;

    public SessaoController(SessaoVotacaoService sessaoService) {
        this.sessaoService = sessaoService;
    }

    @Operation(summary = "Abrir sessao de votacao")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Sessao aberta")
    @PostMapping
    public ResponseEntity<ApiResponse<SessaoResponse>> abrirSessao(
            @PathVariable Long pautaId,
            @Valid @RequestBody(required = false) SessaoCreateRequest request) {
        SessaoVotacao sessao = sessaoService.abrirSessao(pautaId, request);
        SessaoResponse response = toResponse(sessao);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().build().toUri();
        return ResponseEntity.created(location).body(new ApiResponse<>(response, null, new Links(location.toString(), null, null)));
    }

    private SessaoResponse toResponse(SessaoVotacao sessao) {
        return new SessaoResponse(
                sessao.getId(),
                sessao.getPauta().getId(),
                sessao.getAbertaEm(),
                sessao.getEncerraEm(),
                sessao.getEncerradaEm(),
                sessaoService.isOpen(sessao)
        );
    }
}
