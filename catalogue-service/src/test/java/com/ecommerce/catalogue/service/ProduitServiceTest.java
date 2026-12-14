package com.ecommerce.catalogue.service;

import com.ecommerce.catalogue.domain.Produit;
import com.ecommerce.catalogue.dto.ProduitMapper;
import com.ecommerce.catalogue.dto.ProduitRequestDTO;
import com.ecommerce.catalogue.dto.ProduitResponseDTO;
import com.ecommerce.catalogue.exception.ResourceNotFoundException;
import com.ecommerce.catalogue.repository.ProduitRepository;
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
class ProduitServiceTest {

    @Mock
    private ProduitRepository produitRepository;

    private ProduitService produitService;

    @BeforeEach
    void setUp() {
        produitService = new ProduitService(produitRepository, new ProduitMapper());
    }

    @Test
    void getAllProduits_retourneLaListe() {
        when(produitRepository.findAll()).thenReturn(List.of(
                new Produit(1L, "Clavier", "USB", 25.0, 10),
                new Produit(2L, "Souris", "Sans fil", 15.0, 5)));

        List<ProduitResponseDTO> result = produitService.getAllProduits();

        assertEquals(2, result.size());
        assertEquals("Clavier", result.get(0).getNom());
    }

    @Test
    void getProduitById_existant() {
        when(produitRepository.findById(1L)).thenReturn(Optional.of(new Produit(1L, "Clavier", "USB", 25.0, 10)));

        ProduitResponseDTO dto = produitService.getProduitById(1L);

        assertEquals(1L, dto.getId());
        assertEquals(25.0, dto.getPrix());
    }

    @Test
    void getProduitById_inexistant_leveException() {
        when(produitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> produitService.getProduitById(99L));
    }

    @Test
    void createProduit_sauvegarde() {
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> {
            Produit p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        ProduitResponseDTO dto = produitService.createProduit(new ProduitRequestDTO("Ecran", "27 pouces", 199.0, 3));

        assertEquals(10L, dto.getId());
        assertEquals("Ecran", dto.getNom());
        verify(produitRepository).save(any(Produit.class));
    }

    @Test
    void deleteProduit_inexistant_leveException() {
        when(produitRepository.existsById(5L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> produitService.deleteProduit(5L));
        verify(produitRepository, never()).deleteById(any());
    }
}
