package com.assembleia.api.pauta.api;

import com.assembleia.api.pauta.application.PautaService;
import com.assembleia.api.pauta.domain.Pauta;
import com.assembleia.api.shared.api.ApiResponse;
import com.assembleia.api.shared.api.Links;
import com.assembleia.api.shared.api.PageMeta;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("${app.api.base-path}/pautas")
public class PautaController {

    private final PautaService pautaService;

    public PautaController(PautaService pautaService) {
        this.pautaService = pautaService;
    }

    @Operation(summary = "Cadastrar pauta")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Pauta criada")
    @PostMapping
    public ResponseEntity<ApiResponse<PautaResponse>> create(@Valid @RequestBody PautaCreateRequest request) {
        Pauta pauta = pautaService.create(request);
        PautaResponse response = toResponse(pauta);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(pauta.getId()).toUri();
        return ResponseEntity.created(location).body(new ApiResponse<>(response, null, new Links(location.toString(), null, null)));
    }

    @Operation(summary = "Consultar pauta")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pauta encontrada")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PautaResponse>> get(@PathVariable Long id) {
        Pauta pauta = pautaService.getById(id);
        String self = ServletUriComponentsBuilder.fromCurrentRequest().toUriString();
        return ResponseEntity.ok(new ApiResponse<>(toResponse(pauta), null, new Links(self, null, null)));
    }

    @Operation(summary = "Listar pautas")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pautas listadas")
    @GetMapping
    public ResponseEntity<ApiResponse<List<PautaResponse>>> list(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        Page<Pauta> page = pautaService.list(pageable);
        Page<PautaResponse> responsePage = page.map(this::toResponse);
        List<PautaResponse> data = responsePage.getContent();
        PageMeta meta = new PageMeta(page.getTotalElements(), page.getSize(), (int) pageable.getOffset());
        Links links = buildLinks(pageable, page);
        return ResponseEntity.ok(new ApiResponse<>(data, meta, links));
    }

    private Links buildLinks(Pageable pageable, Page<Pauta> page) {
        String self = ServletUriComponentsBuilder.fromCurrentRequest().toUriString();
        String next = page.hasNext()
                ? ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("page", pageable.getPageNumber() + 1)
                .replaceQueryParam("size", pageable.getPageSize())
                .toUriString()
                : null;
        String prev = page.hasPrevious()
                ? ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("page", pageable.getPageNumber() - 1)
                .replaceQueryParam("size", pageable.getPageSize())
                .toUriString()
                : null;
        return new Links(self, next, prev);
    }

    private PautaResponse toResponse(Pauta pauta) {
        return new PautaResponse(pauta.getId(), pauta.getTitulo(), pauta.getDescricao(), pauta.getCriadaEm());
    }
}
