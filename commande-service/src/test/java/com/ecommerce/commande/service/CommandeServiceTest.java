package com.ecommerce.commande.service;

import com.ecommerce.commande.client.CatalogueClient;
import com.ecommerce.commande.domain.Commande;
import com.ecommerce.commande.dto.CommandeMapper;
import com.ecommerce.commande.dto.CommandeRequestDTO;
import com.ecommerce.commande.dto.CommandeResponseDTO;
import com.ecommerce.commande.dto.LigneCommandeRequestDTO;
import com.ecommerce.commande.dto.ProduitDTO;
import com.ecommerce.commande.exception.ResourceNotFoundException;
import com.ecommerce.commande.repository.CommandeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandeServiceTest {

    @Mock
    private CommandeRepository commandeRepository;

    @Mock
    private CatalogueClient catalogueClient;

    private CommandeService commandeService;

    @BeforeEach
    void setUp() {
        commandeService = new CommandeService(commandeRepository, new CommandeMapper(), catalogueClient);
    }

    @Test
    void createCommande_calculeLeMontantViaCatalogue() {
        when(catalogueClient.getProduitById(1L)).thenReturn(new ProduitDTO(1L, "Clavier", "USB", 25.0, 10));
        when(catalogueClient.getProduitById(2L)).thenReturn(new ProduitDTO(2L, "Souris", "Sans fil", 15.0, 5));
        when(commandeRepository.save(any(Commande.class))).thenAnswer(inv -> inv.getArgument(0));

        CommandeRequestDTO request = new CommandeRequestDTO(List.of(
                new LigneCommandeRequestDTO(1L, 2),
                new LigneCommandeRequestDTO(2L, 1)));

        CommandeResponseDTO dto = commandeService.createCommande(request);

        assertEquals(65.0, dto.getMontantTotal());
        assertEquals("EN_ATTENTE", dto.getStatut());
        assertEquals(2, dto.getLignes().size());
        verify(catalogueClient, times(2)).getProduitById(any());
    }

    @Test
    void getCommandeById_inexistante_leveException() {
        when(commandeRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> commandeService.getCommandeById(42L));
    }
}
