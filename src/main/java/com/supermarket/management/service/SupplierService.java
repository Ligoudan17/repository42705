package com.supermarket.management.service;

import com.supermarket.management.entity.Supplier;
import com.supermarket.management.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SupplierService {

    @Autowired
    private SupplierRepository supplierRepository;

    public List<Supplier> findAll() {
        return supplierRepository.findAll();
    }

    public List<Supplier> findActiveSuppliers() {
        return supplierRepository.findByIsActiveTrue();
    }

    public Optional<Supplier> findById(Long id) {
        return supplierRepository.findById(id);
    }

    public Optional<Supplier> findByName(String name) {
        return supplierRepository.findByName(name);
    }

    public List<Supplier> search(String keyword) {
        return supplierRepository.findByNameContainingIgnoreCaseOrContactPersonContainingIgnoreCase(keyword, keyword);
    }

    public Supplier save(Supplier supplier) {
        if (supplier.getId() == null) {
            if (supplierRepository.existsByName(supplier.getName())) {
                throw new RuntimeException("供应商名称已存在");
            }
        } else {
            Optional<Supplier> existingSupplier = supplierRepository.findByName(supplier.getName());
            if (existingSupplier.isPresent() && !existingSupplier.get().getId().equals(supplier.getId())) {
                throw new RuntimeException("供应商名称已存在");
            }
        }
        return supplierRepository.save(supplier);
    }

    public void deleteById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("供应商不存在"));
        
        if (!supplier.getProducts().isEmpty()) {
            throw new RuntimeException("该供应商下还有商品，无法删除");
        }
        
        if (!supplier.getPurchaseOrders().isEmpty()) {
            throw new RuntimeException("该供应商下还有进货订单，无法删除");
        }
        
        supplierRepository.deleteById(id);
    }

    public Supplier toggleActive(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("供应商不存在"));
        supplier.setIsActive(!supplier.getIsActive());
        return supplierRepository.save(supplier);
    }

    public boolean existsByName(String name) {
        return supplierRepository.existsByName(name);
    }
}
