package com.gofix.service;

import com.gofix.dto.ServiceRequest;
import com.gofix.dto.ServiceResponse;
import com.gofix.exception.ConflictException;
import com.gofix.exception.NotFoundException;
import com.gofix.model.ServiceItem;
import com.gofix.repository.ServiceItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;

    public ServiceItemService(ServiceItemRepository serviceItemRepository) {
        this.serviceItemRepository = serviceItemRepository;
    }

    public List<ServiceResponse> getActiveServices() {
        return serviceItemRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(ServiceResponse::from)
                .toList();
    }

    public List<ServiceResponse> getAllServices() {
        return serviceItemRepository.findAllByOrderByNameAsc()
                .stream()
                .map(ServiceResponse::from)
                .toList();
    }

    public ServiceResponse getActiveService(Long id) {
        ServiceItem item = serviceItemRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NotFoundException("Servicio no encontrado"));
        return ServiceResponse.from(item);
    }

    public ServiceResponse getService(Long id) {
        ServiceItem item = serviceItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Servicio no encontrado"));
        return ServiceResponse.from(item);
    }

    @Transactional
    public ServiceResponse create(ServiceRequest request) {
        if (serviceItemRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new ConflictException("Ya existe un servicio con ese nombre");
        }

        ServiceItem item = new ServiceItem();
        applyRequest(item, request);
        item.setActive(request.active() == null || request.active());

        return ServiceResponse.from(serviceItemRepository.save(item));
    }

    @Transactional
    public ServiceResponse update(Long id, ServiceRequest request) {
        ServiceItem item = serviceItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Servicio no encontrado"));

        if (!item.getName().equalsIgnoreCase(request.name().trim())
                && serviceItemRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new ConflictException("Ya existe un servicio con ese nombre");
        }

        applyRequest(item, request);
        if (request.active() != null) {
            item.setActive(request.active());
        }

        return ServiceResponse.from(serviceItemRepository.save(item));
    }

    @Transactional
    public void deactivate(Long id) {
        ServiceItem item = serviceItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Servicio no encontrado"));
        item.setActive(false);
        serviceItemRepository.save(item);
    }

    private void applyRequest(ServiceItem item, ServiceRequest request) {
        item.setName(request.name().trim());
        item.setDescription(request.description().trim());
        item.setPrice(request.price());
        item.setImageUrl(request.imageUrl() != null ? request.imageUrl().trim() : null);
    }
}
