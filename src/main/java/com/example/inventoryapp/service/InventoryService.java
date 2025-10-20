package com.example.inventoryapp.service;

import com.example.inventoryapp.entity.Inventory;
import com.example.inventoryapp.repository.InventoryRepository;
import com.example.inventoryapp.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ItemRepository itemRepository;

    public Page<Inventory> getAllInventories(Pageable pageable) {
        return inventoryRepository.findAll(pageable);
    }

    public Inventory getInventoryById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found with id: " + id));
    }

    public Inventory saveInventory(Inventory inventory) {
        // Validate item exists
        if (!itemRepository.existsById(inventory.getItemId())) {
            throw new RuntimeException("Item not found with id: " + inventory.getItemId());
        }

        // Validate type
        if (!inventory.getType().equals("T") && !inventory.getType().equals("W")) {
            throw new RuntimeException("Type must be 'T' (Top Up) or 'W' (Withdrawal)");
        }

        return inventoryRepository.save(inventory);
    }

    public Inventory updateInventory(Long id, Inventory inventory) {
        Inventory existingInventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found with id: " + id));

        // Validate item exists
        if (!itemRepository.existsById(inventory.getItemId())) {
            throw new RuntimeException("Item not found with id: " + inventory.getItemId());
        }

        // Validate type
        if (!inventory.getType().equals("T") && !inventory.getType().equals("W")) {
            throw new RuntimeException("Type must be 'T' (Top Up) or 'W' (Withdrawal)");
        }

        existingInventory.setItemId(inventory.getItemId());
        existingInventory.setQty(inventory.getQty());
        existingInventory.setType(inventory.getType());

        return inventoryRepository.save(existingInventory);
    }

    public void deleteInventory(Long id) {
        if (!inventoryRepository.existsById(id)) {
            throw new RuntimeException("Inventory not found with id: " + id);
        }
        inventoryRepository.deleteById(id);
    }
}