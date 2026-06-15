package com.gofix.config;

import com.gofix.model.ServiceItem;
import com.gofix.repository.ServiceItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Order(1)
public class ServiceDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ServiceDataInitializer.class);

    private final ServiceItemRepository serviceItemRepository;

    public ServiceDataInitializer(ServiceItemRepository serviceItemRepository) {
        this.serviceItemRepository = serviceItemRepository;
    }

    @Override
    public void run(String... args) {
        ensure("Cambio de pantalla", "Reemplazo de display original dañado", new BigDecimal("79990"));
        ensure("Cambio de batería", "Sustitución de batería con pérdida de autonomía", new BigDecimal("39990"));
        ensure("Cambio de puerto de carga", "Reparación o reemplazo del conector de carga", new BigDecimal("34990"));
        ensure("Diagnóstico general", "Revisión completa del dispositivo e informe técnico", new BigDecimal("15000"));
        ensure("Reparación por agua", "Recuperación de equipos con daño por líquidos", new BigDecimal("89990"));
        ensure("Limpieza interna", "Limpieza profunda de polvo, residuos y suciedad interna", new BigDecimal("24990"));
        ensure("Reparación de parlante y micrófono", "Cambio o reparación de audio y micrófono", new BigDecimal("44990"));
        ensure("Baño químico", "Proceso de recuperación por oxidación severa en placa", new BigDecimal("99990"));

        log.info("Catálogo de servicios verificado");
    }

    private void ensure(String name, String description, BigDecimal price) {
        if (serviceItemRepository.existsByNameIgnoreCase(name)) {
            return;
        }

        ServiceItem item = new ServiceItem();
        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setActive(true);
        serviceItemRepository.save(item);
        log.info("Servicio creado: {}", name);
    }
}
