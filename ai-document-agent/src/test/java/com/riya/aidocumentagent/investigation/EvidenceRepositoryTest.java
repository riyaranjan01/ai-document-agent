package com.riya.aidocumentagent.investigation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class EvidenceRepositoryTest {

    @Autowired
    private InvestigationRepository investigationRepository;

    @Autowired
    private EvidenceRepository evidenceRepository;

    @Test
    void shouldSaveEvidence() {

        Investigation investigation =
                investigationRepository.save(
                        new Investigation("Can I cancel my booking?")
                );

        Evidence evidence = new Evidence(
                investigation,
                8L,
                1L,
                0,
                "Customers can cancel a booking up to 24 hours before check-in."
        );

        Evidence saved = evidenceRepository.save(evidence);

        assertNotNull(saved.getId());
    }
}