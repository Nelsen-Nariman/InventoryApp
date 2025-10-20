package com.example.inventoryapp.service;

import com.example.inventoryapp.entity.Inventory;
import com.example.inventoryapp.entity.Item;
import com.example.inventoryapp.repository.InventoryRepository;
import com.example.inventoryapp.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ItemService {
    private final ItemRepository itemRepository;
    private final InventoryRepository inventoryRepository;

    public Page<Item> getAllItems(Pageable pageable) {
        Page<Item> items = itemRepository.findAll(pageable);
        Map<Long, Integer> stockMap = calculateStockMap();

        items.forEach(item ->
                item.setRemainingStock(stockMap.getOrDefault(item.getId(), 0))
        );

        return items;
    }

    public Item getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));

        item.setRemainingStock(calculateStock(id));
        return item;
    }

    public Item saveItem(Item item) {
        return itemRepository.save(item);
    }

    public Item updateItem(Long id, Item item) {
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));

        existingItem.setName(item.getName());
        existingItem.setPrice(item.getPrice());

        return itemRepository.save(existingItem);
    }

    public void deleteItem(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new RuntimeException("Item not found with id: " + id);
        }
        itemRepository.deleteById(id);
    }

    private Integer calculateStock(Long itemId) {
        List<Inventory> inventories = inventoryRepository.findByItemId(itemId);

        int stock = 0;
        for (Inventory inv : inventories) {
            if ("T".equals(inv.getType())) {
                stock += inv.getQty();
            } else if ("W".equals(inv.getType())) {
                stock -= inv.getQty();
            }
        }

        return stock;
    }

    private Map<Long, Integer> calculateStockMap() {
        Map<Long, Integer> stockMap = new HashMap<>();
        List<Object[]> results = inventoryRepository.calculateStockByItem();

        for (Object[] result : results) {
            Long itemId = ((Number) result[0]).longValue();
            Integer stock = ((Number) result[1]).intValue();
            stockMap.put(itemId, stock);
        }

        return stockMap;
    }
}