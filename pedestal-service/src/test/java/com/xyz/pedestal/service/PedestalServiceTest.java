package com.xyz.pedestal.service;

import com.xyz.pedestal.client.PortClient;
import com.xyz.pedestal.dto.PedestalRequest;
import com.xyz.pedestal.entity.Pedestal;
import com.xyz.pedestal.entity.PedestalStatus;
import com.xyz.pedestal.exception.DuplicateSerialNumberException;
import com.xyz.pedestal.exception.PortNotFoundException;
import com.xyz.pedestal.repository.PedestalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedestalServiceTest {

    @Mock
    PedestalRepository repository;

    @Mock
    PortClient portClient;

    @InjectMocks
    PedestalService service;

    private PedestalRequest request(Long portId) {
        return new PedestalRequest("XYZ-PED-001", "Borne Ponton A1", portId, "A", PedestalStatus.ACTIVE);
    }

    @Test
    void create_refuse_une_borne_dont_le_port_n_existe_pas() {
        when(portClient.exists(999L)).thenReturn(false);

        assertThrows(PortNotFoundException.class, () -> service.create(request(999L)));

        verify(repository, never()).save(any());
    }

    @Test
    void create_refuse_un_numero_de_serie_deja_utilise() {
        when(portClient.exists(1L)).thenReturn(true);
        when(repository.existsBySerialNumber("XYZ-PED-001")).thenReturn(true);

        assertThrows(DuplicateSerialNumberException.class, () -> service.create(request(1L)));

        verify(repository, never()).save(any());
    }

    @Test
    void create_enregistre_une_borne_valide() {
        when(portClient.exists(1L)).thenReturn(true);
        when(repository.existsBySerialNumber("XYZ-PED-001")).thenReturn(false);
        when(repository.save(any(Pedestal.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedestal result = service.create(request(1L));

        assertEquals("XYZ-PED-001", result.getSerialNumber());
        assertEquals(1L, result.getPortId());
        assertEquals(PedestalStatus.ACTIVE, result.getStatus());
        verify(repository).save(any(Pedestal.class));
    }
}