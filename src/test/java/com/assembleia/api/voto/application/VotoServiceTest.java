package com.assembleia.api.voto.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.assembleia.api.pauta.application.PautaService;
import com.assembleia.api.pauta.domain.Pauta;
import com.assembleia.api.sessao.application.SessaoVotacaoService;
import com.assembleia.api.sessao.domain.SessaoVotacao;
import com.assembleia.api.shared.exception.ConflictException;
import com.assembleia.api.shared.infrastructure.messaging.KafkaEventPublisher;
import com.assembleia.api.voto.api.ResultadoResponse;
import com.assembleia.api.voto.api.ResultadoStatus;
import com.assembleia.api.voto.api.VotoCreateRequest;
import com.assembleia.api.voto.domain.Voto;
import com.assembleia.api.voto.domain.VotoValor;
import com.assembleia.api.voto.infrastructure.VotoRepository;
import com.assembleia.api.voto.infrastructure.cpf.CpfValidationClient;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class VotoServiceTest {

    @Mock
    private VotoRepository votoRepository;
    @Mock
    private PautaService pautaService;
    @Mock
    private SessaoVotacaoService sessaoService;
    @Mock
    private CpfValidationClient cpfValidationClient;
    @Mock
    private KafkaEventPublisher eventPublisher;

    private VotoService votoService;
    private Clock clock;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        clock = Clock.fixed(Instant.parse("2026-01-29T10:00:00Z"), ZoneOffset.UTC);
        votoService = new VotoService(votoRepository, pautaService, sessaoService, cpfValidationClient, eventPublisher, clock);
    }

    @Test
    void deveRegistrarVotoQuandoSessaoAberta() {
        Pauta pauta = Pauta.builder().id(1L).build();
        SessaoVotacao sessao = SessaoVotacao.builder()
                .id(10L)
                .pauta(pauta)
                .abertaEm(OffsetDateTime.now(clock))
                .encerraEm(OffsetDateTime.now(clock).plusMinutes(1))
                .build();
        VotoCreateRequest request = new VotoCreateRequest("associado-1", "12345678901", VotoValor.SIM, null, null, null);
        when(pautaService.getById(1L)).thenReturn(pauta);
        when(sessaoService.getByPautaId(1L)).thenReturn(sessao);
        when(sessaoService.isOpen(sessao)).thenReturn(true);
        when(votoRepository.existsByPautaIdAndAssociadoId(1L, "associado-1")).thenReturn(false);
        when(votoRepository.save(any(Voto.class))).thenAnswer(invocation -> {
            Voto voto = invocation.getArgument(0);
            voto.setId(100L);
            return voto;
        });

        Voto salvo = votoService.registrarVoto(1L, request);

        assertEquals(100L, salvo.getId());
        ArgumentCaptor<Voto> captor = ArgumentCaptor.forClass(Voto.class);
        verify(votoRepository).save(captor.capture());
        assertEquals("associado-1", captor.getValue().getAssociadoId());
        verify(eventPublisher).publishVotoRegistrado(any());
    }

    @Test
    void deveRejeitarVotoDuplicado() {
        Pauta pauta = Pauta.builder().id(1L).build();
        SessaoVotacao sessao = SessaoVotacao.builder()
                .id(10L)
                .pauta(pauta)
                .abertaEm(OffsetDateTime.now(clock))
                .encerraEm(OffsetDateTime.now(clock).plusMinutes(1))
                .build();
        VotoCreateRequest request = new VotoCreateRequest("associado-1", "12345678901", VotoValor.SIM, null, null, null);
        when(pautaService.getById(1L)).thenReturn(pauta);
        when(sessaoService.getByPautaId(1L)).thenReturn(sessao);
        when(sessaoService.isOpen(sessao)).thenReturn(true);
        when(votoRepository.existsByPautaIdAndAssociadoId(1L, "associado-1")).thenReturn(true);

        assertThrows(ConflictException.class, () -> votoService.registrarVoto(1L, request));
    }

    @Test
    void deveRetornarResultado() {
        Pauta pauta = Pauta.builder().id(1L).build();
        SessaoVotacao sessao = SessaoVotacao.builder()
                .id(10L)
                .pauta(pauta)
                .abertaEm(OffsetDateTime.now(clock))
                .encerraEm(OffsetDateTime.now(clock).plusMinutes(1))
                .build();
        when(pautaService.getById(1L)).thenReturn(pauta);
        when(sessaoService.getByPautaId(1L)).thenReturn(sessao);
        when(sessaoService.isOpen(sessao)).thenReturn(true);
        when(votoRepository.countByPautaIdAndValor(1L, VotoValor.SIM)).thenReturn(2L);
        when(votoRepository.countByPautaIdAndValor(1L, VotoValor.NAO)).thenReturn(1L);

        ResultadoResponse resultado = votoService.resultado(1L);

        assertEquals(3L, resultado.total());
        assertEquals(ResultadoStatus.ABERTA, resultado.status());
        verify(votoRepository).countByPautaIdAndValor(eq(1L), eq(VotoValor.SIM));
    }
}
