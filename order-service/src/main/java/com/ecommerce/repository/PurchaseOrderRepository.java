package com.ecommerce.repository;

import com.ecommerce.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder,Long>
{
    List<PurchaseOrder> findByUserId(Long userId);

    Page<PurchaseOrder> findByUserId(Long userId, Pageable pageable);

    Optional<PurchaseOrder> findByIdAndUserId(Long id, Long userId);

    Page<PurchaseOrder> findAll(Pageable pageable);

}

