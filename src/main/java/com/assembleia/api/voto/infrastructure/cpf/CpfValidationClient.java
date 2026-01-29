package com.assembleia.api.voto.infrastructure.cpf;

import com.assembleia.api.shared.exception.BadRequestException;
import com.assembleia.api.shared.exception.ForbiddenException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class CpfValidationClient {

    private final RestClient restClient;

    public CpfValidationClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public void validateCpf(String cpf) {
        try {
            CpfValidationResponse response = restClient.get()
                    .uri("/{cpf}", cpf)
                    .retrieve()
                    .body(CpfValidationResponse.class);
            if (response == null || response.status() == null) {
                throw new BadRequestException("CPF_INVALIDO", "CPF invalido");
            }
            if (response.status() == CpfStatus.UNABLE_TO_VOTE) {
                throw new ForbiddenException("CPF_NAO_PODE_VOTAR", "CPF nao pode votar");
            }
        } catch (HttpClientErrorException.NotFound ex) {
            throw new BadRequestException("CPF_INVALIDO", "CPF invalido");
        }
    }
}
