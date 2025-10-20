package com.example.inventoryapp.repository;

import com.example.inventoryapp.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    List<Inventory> findByItemId(Long itemId);

    @Query("SELECT i.itemId, " +
            "SUM(CASE WHEN i.type = 'T' THEN i.qty ELSE 0 END) - " +
            "SUM(CASE WHEN i.type = 'W' THEN i.qty ELSE 0 END) as stock " +
            "FROM Inventory i GROUP BY i.itemId")
    List<Object[]> calculateStockByItem();
}