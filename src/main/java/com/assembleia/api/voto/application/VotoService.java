package com.assembleia.api.voto.application;

import com.assembleia.api.pauta.application.PautaService;
import com.assembleia.api.pauta.domain.Pauta;
import com.assembleia.api.sessao.application.SessaoVotacaoService;
import com.assembleia.api.sessao.domain.SessaoVotacao;
import com.assembleia.api.shared.exception.ConflictException;
import com.assembleia.api.shared.exception.NotFoundException;
import com.assembleia.api.shared.infrastructure.messaging.KafkaEventPublisher;
import com.assembleia.api.shared.infrastructure.messaging.VotoRegistradoEvent;
import com.assembleia.api.voto.api.ResultadoResponse;
import com.assembleia.api.voto.api.ResultadoStatus;
import com.assembleia.api.voto.api.VotoCreateRequest;
import com.assembleia.api.voto.domain.Voto;
import com.assembleia.api.voto.domain.VotoValor;
import com.assembleia.api.voto.infrastructure.VotoRepository;
import com.assembleia.api.voto.infrastructure.cpf.CpfValidationClient;
import java.time.Clock;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VotoService {

    private final VotoRepository votoRepository;
    private final PautaService pautaService;
    private final SessaoVotacaoService sessaoService;
    private final CpfValidationClient cpfValidationClient;
    private final KafkaEventPublisher eventPublisher;
    private final Clock clock;

    public VotoService(VotoRepository votoRepository, PautaService pautaService, SessaoVotacaoService sessaoService,
                       CpfValidationClient cpfValidationClient, KafkaEventPublisher eventPublisher, Clock clock) {
        this.votoRepository = votoRepository;
        this.pautaService = pautaService;
        this.sessaoService = sessaoService;
        this.cpfValidationClient = cpfValidationClient;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Transactional
    public Voto registrarVoto(Long pautaId, VotoCreateRequest request) {
        Pauta pauta = pautaService.getById(pautaId);
        SessaoVotacao sessao = sessaoService.getByPautaId(pautaId);
        if (!sessaoService.isOpen(sessao)) {
            throw new ConflictException("SESSAO_ENCERRADA", "Sessao de votacao encerrada");
        }
        if (votoRepository.existsByPautaIdAndAssociadoId(pautaId, request.associadoId())) {
            throw new ConflictException("VOTO_DUPLICADO", "Associado ja votou na pauta");
        }
        cpfValidationClient.validateCpf(request.cpf());
        Voto voto = Voto.builder()
                .pauta(pauta)
                .associadoId(request.associadoId())
                .cpf(request.cpf())
                .valor(request.valor())
                .criadoEm(OffsetDateTime.now(clock))
                .build();
        Voto salvo = votoRepository.save(voto);
        VotoRegistradoEvent event = new VotoRegistradoEvent(
                pautaId,
                salvo.getId(),
                salvo.getAssociadoId(),
                salvo.getCpf(),
                salvo.getValor().name(),
                salvo.getCriadoEm()
        );
        eventPublisher.publishVotoRegistrado(event);
        return salvo;
    }

    public ResultadoResponse resultado(Long pautaId) {
        pautaService.getById(pautaId);
        SessaoVotacao sessao = sessaoService.getByPautaId(pautaId);
        long totalSim = votoRepository.countByPautaIdAndValor(pautaId, VotoValor.SIM);
        long totalNao = votoRepository.countByPautaIdAndValor(pautaId, VotoValor.NAO);
        ResultadoStatus status = sessaoService.isOpen(sessao) ? ResultadoStatus.ABERTA : ResultadoStatus.ENCERRADA;
        return new ResultadoResponse(pautaId, totalSim, totalNao, totalSim + totalNao, status);
    }

    public Voto getByPautaAndAssociado(Long pautaId, String associadoId) {
        return votoRepository.findByPautaIdAndAssociadoId(pautaId, associadoId)
                .orElseThrow(() -> new NotFoundException("VOTO_NOT_FOUND", "Voto nao encontrado"));
    }
}
