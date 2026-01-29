package com.assembleia.api.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.assembleia.api.pauta.domain.Pauta;
import com.assembleia.api.pauta.infrastructure.PautaRepository;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("it")
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
@EnabledIfEnvironmentVariable(named = "DB_USER", matches = ".+")
@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
class PautaRepositoryIntegrationTest {

    @Autowired
    private PautaRepository pautaRepository;

    @Test
    void devePersistirPautaNoOracle() {
        Pauta pauta = Pauta.builder()
                .titulo("Pauta Integracao")
                .descricao("Teste Oracle")
                .criadaEm(OffsetDateTime.now())
                .build();
        Pauta saved = pautaRepository.save(pauta);

        Pauta found = pautaRepository.findById(saved.getId()).orElseThrow();

        assertEquals(saved.getId(), found.getId());
        assertEquals("Pauta Integracao", found.getTitulo());
    }
}
