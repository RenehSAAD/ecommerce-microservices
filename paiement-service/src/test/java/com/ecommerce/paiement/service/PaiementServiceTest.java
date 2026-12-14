package com.ecommerce.paiement.service;

import com.ecommerce.paiement.client.CommandeClient;
import com.ecommerce.paiement.domain.Paiement;
import com.ecommerce.paiement.dto.CommandeDTO;
import com.ecommerce.paiement.dto.PaiementMapper;
import com.ecommerce.paiement.dto.PaiementRequestDTO;
import com.ecommerce.paiement.dto.PaiementResponseDTO;
import com.ecommerce.paiement.exception.ResourceNotFoundException;
import com.ecommerce.paiement.repository.PaiementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaiementServiceTest {

    @Mock
    private PaiementRepository paiementRepository;

    @Mock
    private CommandeClient commandeClient;

    private PaiementService paiementService;

    @BeforeEach
    void setUp() {
        paiementService = new PaiementService(paiementRepository, new PaiementMapper(), commandeClient);
    }

    @Test
    void createPaiement_recupereLeMontantDeLaCommande() {
        when(commandeClient.getCommandeById(7L))
                .thenReturn(new CommandeDTO(7L, LocalDateTime.now(), "EN_ATTENTE", 120.0));
        when(paiementRepository.save(any(Paiement.class))).thenAnswer(inv -> inv.getArgument(0));

        PaiementResponseDTO dto = paiementService.createPaiement(new PaiementRequestDTO(7L, "CARTE_BANCAIRE"));

        assertEquals(7L, dto.getCommandeId());
        assertEquals(120.0, dto.getMontant());
        assertEquals("ACCEPTE", dto.getStatut());
    }

    @Test
    void getPaiementById_inexistant_leveException() {
        when(paiementRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> paiementService.getPaiementById(3L));
    }
}
