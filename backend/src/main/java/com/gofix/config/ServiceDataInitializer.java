package com.gofix.config;

import com.gofix.model.ServiceItem;
import com.gofix.repository.ServiceItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ServiceDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ServiceDataInitializer.class);

    private final ServiceItemRepository serviceItemRepository;

    public ServiceDataInitializer(ServiceItemRepository serviceItemRepository) {
        this.serviceItemRepository = serviceItemRepository;
    }

    @Override
    public void run(String... args) {
        if (serviceItemRepository.count() > 0) {
            return;
        }

        create("Cambio de pantalla", "Reemplazo de display original dañado", new BigDecimal("79990"));
        create("Cambio de batería", "Sustitución de batería con pérdida de autonomía", new BigDecimal("39990"));
        create("Cambio de puerto de carga", "Reparación o reemplazo del conector de carga", new BigDecimal("34990"));
        create("Diagnóstico general", "Revisión completa del dispositivo e informe técnico", new BigDecimal("15000"));

        log.info("Catálogo inicial de servicios creado");
    }

    private void create(String name, String description, BigDecimal price) {
        ServiceItem item = new ServiceItem();
        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setActive(true);
        serviceItemRepository.save(item);
    }
}
