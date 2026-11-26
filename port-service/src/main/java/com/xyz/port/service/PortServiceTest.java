package com.xyz.port.service;

import com.xyz.port.dto.PortRequest;
import com.xyz.port.entity.Port;
import com.xyz.port.exception.PortNotFoundException;
import com.xyz.port.repository.PortRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortServiceTest {

    @Mock
    PortRepository repository;

    @InjectMocks
    PortService service;

    @Test
    void create_enregistre_le_port_avec_les_donnees_de_la_requete() {
        when(repository.save(any(Port.class))).thenAnswer(inv -> inv.getArgument(0));

        Port result = service.create(new PortRequest("Port de Sidi Bou Said", "Tunis", 120));

        assertEquals("Port de Sidi Bou Said", result.getName());
        assertEquals("Tunis", result.getCity());
        assertEquals(120, result.getCapacity());
        verify(repository).save(any(Port.class));
    }

    @Test
    void findById_leve_une_exception_si_le_port_n_existe_pas() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(PortNotFoundException.class, () -> service.findById(999L));
    }

    @Test
    void update_modifie_les_champs_du_port_existant() {
        Port existing = new Port();
        existing.setName("Ancien nom");
        existing.setCity("Ancienne ville");
        existing.setCapacity(50);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Port.class))).thenAnswer(inv -> inv.getArgument(0));

        Port result = service.update(1L, new PortRequest("Nouveau nom", "Sousse", 200));

        assertEquals("Nouveau nom", result.getName());
        assertEquals("Sousse", result.getCity());
        assertEquals(200, result.getCapacity());
    }
}