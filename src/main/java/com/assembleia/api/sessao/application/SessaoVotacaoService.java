package com.assembleia.api.sessao.application;

import com.assembleia.api.config.AppProperties;
import com.assembleia.api.pauta.application.PautaService;
import com.assembleia.api.pauta.domain.Pauta;
import com.assembleia.api.sessao.api.SessaoCreateRequest;
import com.assembleia.api.sessao.domain.SessaoVotacao;
import com.assembleia.api.sessao.infrastructure.SessaoVotacaoRepository;
import com.assembleia.api.shared.exception.ConflictException;
import com.assembleia.api.shared.exception.NotFoundException;
import com.assembleia.api.shared.infrastructure.messaging.KafkaEventPublisher;
import com.assembleia.api.shared.infrastructure.messaging.SessaoEncerradaEvent;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessaoVotacaoService {

    private final SessaoVotacaoRepository sessaoRepository;
    private final PautaService pautaService;
    private final AppProperties properties;
    private final Clock clock;
    private final KafkaEventPublisher eventPublisher;

    public SessaoVotacaoService(SessaoVotacaoRepository sessaoRepository, PautaService pautaService,
                                AppProperties properties, Clock clock, KafkaEventPublisher eventPublisher) {
        this.sessaoRepository = sessaoRepository;
        this.pautaService = pautaService;
        this.properties = properties;
        this.clock = clock;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public SessaoVotacao abrirSessao(Long pautaId, SessaoCreateRequest request) {
        if (sessaoRepository.findByPautaId(pautaId).isPresent()) {
            throw new ConflictException("SESSAO_JA_EXISTE", "Sessao de votacao ja aberta para pauta");
        }
        Pauta pauta = pautaService.getById(pautaId);
        int minutos = request != null && request.duracaoMinutos() != null
                ? request.duracaoMinutos()
                : properties.sessao().duracaoPadraoMinutos();
        OffsetDateTime abertaEm = OffsetDateTime.now(clock);
        SessaoVotacao sessao = SessaoVotacao.builder()
                .pauta(pauta)
                .abertaEm(abertaEm)
                .encerraEm(abertaEm.plusMinutes(minutos))
                .build();
        return sessaoRepository.save(sessao);
    }

    public SessaoVotacao getByPautaId(Long pautaId) {
        return sessaoRepository.findByPautaId(pautaId)
                .orElseThrow(() -> new NotFoundException("SESSAO_NOT_FOUND", "Sessao nao encontrada"));
    }

    public boolean isOpen(SessaoVotacao sessao) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        return sessao.getEncerradaEm() == null && now.isBefore(sessao.getEncerraEm());
    }

    @Transactional
    @Scheduled(fixedDelayString = "${app.sessao.verificacao-intervalo-ms:10000}")
    public void encerrarSessoesExpiradas() {
        OffsetDateTime now = OffsetDateTime.now(clock);
        List<SessaoVotacao> expiradas = sessaoRepository.findByEncerradaEmIsNullAndEncerraEmBefore(now);
        for (SessaoVotacao sessao : expiradas) {
            sessao.setEncerradaEm(now);
            SessaoEncerradaEvent event = new SessaoEncerradaEvent(
                    sessao.getPauta().getId(),
                    sessao.getId(),
                    sessao.getAbertaEm(),
                    sessao.getEncerraEm(),
                    sessao.getEncerradaEm()
            );
            eventPublisher.publishSessaoEncerrada(event);
        }
        sessaoRepository.saveAll(expiradas);
    }
}
