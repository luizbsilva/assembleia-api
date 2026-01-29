package com.assembleia.api.pauta.application;

import com.assembleia.api.pauta.api.PautaCreateRequest;
import com.assembleia.api.pauta.domain.Pauta;
import com.assembleia.api.pauta.infrastructure.PautaRepository;
import com.assembleia.api.shared.exception.NotFoundException;
import java.time.Clock;
import java.time.OffsetDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PautaService {

    private final PautaRepository pautaRepository;
    private final Clock clock;

    public PautaService(PautaRepository pautaRepository, Clock clock) {
        this.pautaRepository = pautaRepository;
        this.clock = clock;
    }

    public Pauta create(PautaCreateRequest request) {
        Pauta pauta = Pauta.builder()
                .titulo(request.titulo())
                .descricao(request.descricao())
                .criadaEm(OffsetDateTime.now(clock))
                .build();
        return pautaRepository.save(pauta);
    }

    public Pauta getById(Long id) {
        return pautaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("PAUTA_NOT_FOUND", "Pauta nao encontrada"));
    }

    public Page<Pauta> list(Pageable pageable) {
        return pautaRepository.findAll(pageable);
    }
}
