package com.assembleia.api.sessao.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.assembleia.api.config.AppProperties;
import com.assembleia.api.pauta.application.PautaService;
import com.assembleia.api.pauta.domain.Pauta;
import com.assembleia.api.sessao.domain.SessaoVotacao;
import com.assembleia.api.sessao.infrastructure.SessaoVotacaoRepository;
import com.assembleia.api.shared.exception.ConflictException;
import com.assembleia.api.shared.infrastructure.messaging.KafkaEventPublisher;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class SessaoVotacaoServiceTest {

    @Mock
    private SessaoVotacaoRepository sessaoRepository;
    @Mock
    private PautaService pautaService;
    @Mock
    private KafkaEventPublisher eventPublisher;

    private SessaoVotacaoService sessaoService;
    private Clock clock;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        clock = Clock.fixed(Instant.parse("2026-01-29T10:00:00Z"), ZoneOffset.UTC);
        AppProperties properties = new AppProperties(
                new AppProperties.Api("/v1"),
                new AppProperties.Sessao(1),
                new AppProperties.Cpf("http://localhost"),
                new AppProperties.Kafka(new AppProperties.Topics("voto", "sessao"))
        );
        sessaoService = new SessaoVotacaoService(sessaoRepository, pautaService, properties, clock, eventPublisher);
    }

    @Test
    void deveAbrirSessaoComDuracaoPadrao() {
        Pauta pauta = Pauta.builder().id(1L).build();
        when(sessaoRepository.findByPautaId(1L)).thenReturn(Optional.empty());
        when(pautaService.getById(1L)).thenReturn(pauta);
        when(sessaoRepository.save(any(SessaoVotacao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SessaoVotacao sessao = sessaoService.abrirSessao(1L, null);

        assertEquals(pauta, sessao.getPauta());
        assertEquals(sessao.getAbertaEm().plusMinutes(1), sessao.getEncerraEm());
    }

    @Test
    void deveRejeitarSegundaSessaoParaPauta() {
        when(sessaoRepository.findByPautaId(1L)).thenReturn(Optional.of(SessaoVotacao.builder().id(10L).build()));
        assertThrows(ConflictException.class, () -> sessaoService.abrirSessao(1L, null));
    }
}
