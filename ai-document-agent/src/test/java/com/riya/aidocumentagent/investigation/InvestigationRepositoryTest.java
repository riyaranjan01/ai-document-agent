package com.riya.aidocumentagent.investigation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class InvestigationRepositoryTest {

    @Autowired
    private InvestigationRepository investigationRepository;

    @Test
    void shouldSaveInvestigation() {

        Investigation investigation =
                new Investigation("Can I cancel my booking?");

        Investigation saved =
                investigationRepository.save(investigation);

        assertNotNull(saved.getId());
    }
}