package com.xyz.consumption.service;

import com.xyz.consumption.client.PedestalClient;
import com.xyz.consumption.dto.ConsumptionRequest;
import com.xyz.consumption.entity.Consumption;
import com.xyz.consumption.entity.ResourceType;
import com.xyz.consumption.event.MeasurementEventPublisher;
import com.xyz.consumption.exception.DuplicateMeasurementException;
import com.xyz.consumption.exception.PedestalNotFoundException;
import com.xyz.consumption.repository.ConsumptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsumptionServiceTest {

    @Mock
    ConsumptionRepository repository;

    @Mock
    PedestalClient pedestalClient;

    @Mock
    MeasurementEventPublisher eventPublisher;

    @InjectMocks
    ConsumptionService service;

    private static final Instant MEASURED_AT = Instant.parse("2026-11-19T08:00:00Z");

    @Test
    void create_genere_un_identifiant_deduit_l_unite_et_publie_l_evenement() {
        when(pedestalClient.exists(1L)).thenReturn(true);
        when(repository.save(any(Consumption.class))).thenAnswer(inv -> inv.getArgument(0));

        ConsumptionRequest request =
                new ConsumptionRequest(null, 1L, ResourceType.ELECTRICITY, new BigDecimal("8.7"), MEASURED_AT);

        Consumption result = service.create(request);

        assertNotNull(result.getMeasurementId());
        assertFalse(result.getMeasurementId().isBlank());
        assertEquals("kWh", result.getUnit());
        assertNotNull(result.getReceivedAt());
        verify(eventPublisher).publish(result);
    }

    @Test
    void create_refuse_une_mesure_deja_enregistree_et_ne_publie_rien() {
        when(pedestalClient.exists(1L)).thenReturn(true);
        when(repository.existsByMeasurementId("evt-MAR-12001")).thenReturn(true);

        ConsumptionRequest request =
                new ConsumptionRequest("evt-MAR-12001", 1L, ResourceType.WATER, new BigDecimal("2.5"), MEASURED_AT);

        assertThrows(DuplicateMeasurementException.class, () -> service.create(request));

        verify(repository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void create_refuse_une_mesure_pour_une_borne_inexistante() {
        when(pedestalClient.exists(999L)).thenReturn(false);

        ConsumptionRequest request =
                new ConsumptionRequest(null, 999L, ResourceType.ELECTRICITY, new BigDecimal("8.7"), MEASURED_AT);

        assertThrows(PedestalNotFoundException.class, () -> service.create(request));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void l_unite_depend_de_la_ressource() {
        assertEquals("kWh", ResourceType.ELECTRICITY.getUnit());
        assertEquals("m3", ResourceType.WATER.getUnit());
        assertEquals("m3", ResourceType.GAS.getUnit());
    }
}