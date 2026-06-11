package com.gofix.service;

import com.gofix.dto.ServiceRequest;
import com.gofix.exception.ConflictException;
import com.gofix.exception.NotFoundException;
import com.gofix.model.ServiceItem;
import com.gofix.repository.ServiceItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceItemServiceTest {

    @Mock
    private ServiceItemRepository serviceItemRepository;

    private ServiceItemService serviceItemService;

    @BeforeEach
    void setUp() {
        serviceItemService = new ServiceItemService(serviceItemRepository);
    }

    @Test
    void getActiveServicesShouldReturnOnlyActiveItems() {
        when(serviceItemRepository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(buildItem(1L, "Cambio de batería")));

        var result = serviceItemService.getActiveServices();

        assertEquals(1, result.size());
        assertEquals("Cambio de batería", result.getFirst().name());
    }

    @Test
    void createShouldFailWhenNameExists() {
        ServiceRequest request = new ServiceRequest(
                "Cambio de pantalla",
                "Descripción de prueba",
                new BigDecimal("79990"),
                null,
                true
        );

        when(serviceItemRepository.existsByNameIgnoreCase("Cambio de pantalla")).thenReturn(true);

        assertThrows(ConflictException.class, () -> serviceItemService.create(request));
    }

    @Test
    void updateShouldFailWhenServiceNotFound() {
        ServiceRequest request = new ServiceRequest(
                "Nuevo servicio",
                "Descripción de prueba",
                new BigDecimal("10000"),
                null,
                true
        );

        when(serviceItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> serviceItemService.update(99L, request));
    }

    @Test
    void deactivateShouldSetActiveFalse() {
        ServiceItem item = buildItem(1L, "Diagnóstico general");
        when(serviceItemRepository.findById(1L)).thenReturn(Optional.of(item));

        serviceItemService.deactivate(1L);

        verify(serviceItemRepository).save(item);
        assertEquals(false, item.isActive());
    }

    @Test
    void createShouldPersistNewService() {
        ServiceRequest request = new ServiceRequest(
                "Limpieza interna",
                "Limpieza y mantención del dispositivo",
                new BigDecimal("19990"),
                null,
                true
        );

        when(serviceItemRepository.existsByNameIgnoreCase("Limpieza interna")).thenReturn(false);
        when(serviceItemRepository.save(any(ServiceItem.class))).thenAnswer(invocation -> {
            ServiceItem item = invocation.getArgument(0);
            item.setId(5L);
            return item;
        });

        var response = serviceItemService.create(request);

        assertEquals(5L, response.id());
        assertEquals("Limpieza interna", response.name());
    }

    private ServiceItem buildItem(Long id, String name) {
        ServiceItem item = new ServiceItem();
        item.setId(id);
        item.setName(name);
        item.setDescription("Descripción");
        item.setPrice(new BigDecimal("10000"));
        item.setActive(true);
        return item;
    }
}
