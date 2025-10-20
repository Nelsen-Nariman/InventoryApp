package com.example.inventoryapp.service;

import com.example.inventoryapp.entity.Inventory;
import com.example.inventoryapp.entity.Item;
import com.example.inventoryapp.entity.Order;
import com.example.inventoryapp.repository.InventoryRepository;
import com.example.inventoryapp.repository.ItemRepository;
import com.example.inventoryapp.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final InventoryRepository inventoryRepository;

    public Page<Order> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    @Transactional
    public Order saveOrder(Order order) {
        // Validate item exists
        Item item = itemRepository.findById(order.getItemId())
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + order.getItemId()));

        // Check stock availability
        int availableStock = calculateStock(order.getItemId());
        if (availableStock < order.getQty()) {
            throw new RuntimeException("Insufficient stock. Available: " + availableStock + ", Required: " + order.getQty());
        }

        // Generate order number if not provided
        if (order.getOrderNo() == null || order.getOrderNo().isEmpty()) {
            order.setOrderNo(generateOrderNo());
        }

        // Calculate price
        order.setPrice(item.getPrice());

        // Save order
        Order savedOrder = orderRepository.save(order);

        // Create withdrawal inventory entry
        Inventory withdrawal = new Inventory();
        withdrawal.setItemId(order.getItemId());
        withdrawal.setQty(order.getQty());
        withdrawal.setType("W");
        inventoryRepository.save(withdrawal);

        return savedOrder;
    }

    @Transactional
    public Order updateOrder(Long id, Order order) {
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

        // Validate item exists
        Item item = itemRepository.findById(order.getItemId())
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + order.getItemId()));

        // If item or quantity changed, check stock
        if (!existingOrder.getItemId().equals(order.getItemId()) ||
                !existingOrder.getQty().equals(order.getQty())) {

            int availableStock = calculateStock(order.getItemId());
            // Add back the old order quantity to available stock
            if (existingOrder.getItemId().equals(order.getItemId())) {
                availableStock += existingOrder.getQty();
            }

            if (availableStock < order.getQty()) {
                throw new RuntimeException("Insufficient stock. Available: " + availableStock + ", Required: " + order.getQty());
            }
        }

        existingOrder.setItemId(order.getItemId());
        existingOrder.setQty(order.getQty());
        existingOrder.setPrice(item.getPrice());

        return orderRepository.save(existingOrder);
    }

    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order not found with id: " + id);
        }
        orderRepository.deleteById(id);
    }

    private int calculateStock(Long itemId) {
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

    private String generateOrderNo() {
        int count = (int) orderRepository.count() + 1;
        return "O" + count;
    }
}