package com.assembleia.api.pauta.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.assembleia.api.pauta.api.PautaCreateRequest;
import com.assembleia.api.pauta.domain.Pauta;
import com.assembleia.api.pauta.infrastructure.PautaRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class PautaServiceTest {

    @Mock
    private PautaRepository pautaRepository;

    private PautaService pautaService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        Clock clock = Clock.fixed(Instant.parse("2026-01-29T10:00:00Z"), ZoneOffset.UTC);
        pautaService = new PautaService(pautaRepository, clock);
    }

    @Test
    void deveCriarPauta() {
        PautaCreateRequest request = new PautaCreateRequest("Titulo", "Descricao", null, null);
        when(pautaRepository.save(any(Pauta.class))).thenAnswer(invocation -> {
            Pauta pauta = invocation.getArgument(0);
            pauta.setId(1L);
            return pauta;
        });

        Pauta pauta = pautaService.create(request);

        assertEquals(1L, pauta.getId());
        assertEquals("Titulo", pauta.getTitulo());
    }
}
