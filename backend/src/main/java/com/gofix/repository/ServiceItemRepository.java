package com.gofix.repository;

import com.gofix.model.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {

    List<ServiceItem> findByActiveTrueOrderByNameAsc();

    List<ServiceItem> findAllByOrderByNameAsc();

    Optional<ServiceItem> findByIdAndActiveTrue(Long id);

    boolean existsByNameIgnoreCase(String name);

    Optional<ServiceItem> findByNameIgnoreCase(String name);
}
