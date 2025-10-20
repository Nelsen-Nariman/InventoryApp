package com.example.inventoryapp.service;

import com.example.inventoryapp.entity.Inventory;
import com.example.inventoryapp.entity.Item;
import com.example.inventoryapp.entity.Order;
import com.example.inventoryapp.repository.InventoryRepository;
import com.example.inventoryapp.repository.ItemRepository;
import com.example.inventoryapp.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;
    private Item testItem;
    private List<Inventory> testInventories;

    @BeforeEach
    void setUp() {
        testItem = new Item();
        testItem.setId(1L);
        testItem.setName("Pen");
        testItem.setPrice(5);

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setOrderNo("O1");
        testOrder.setItemId(1L);
        testOrder.setQty(2);
        testOrder.setPrice(10);

        testInventories = new ArrayList<>();
        Inventory inv1 = new Inventory();
        inv1.setItemId(1L);
        inv1.setQty(10);
        inv1.setType("T");
        testInventories.add(inv1);
    }

    @Test
    void testGetAllOrders_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<Order> orders = List.of(testOrder);
        Page<Order> orderPage = new PageImpl<>(orders);

        when(orderRepository.findAll(pageable)).thenReturn(orderPage);

        // Act
        Page<Order> result = orderService.getAllOrders(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("O1", result.getContent().get(0).getOrderNo());
        verify(orderRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetOrderById_Success() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // Act
        Order result = orderService.getOrderById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("O1", result.getOrderNo());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void testGetOrderById_NotFound() {
        // Arrange
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.getOrderById(999L);
        });

        assertEquals("Order not found with id: 999", exception.getMessage());
    }

    @Test
    void testSaveOrder_Success() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(inventoryRepository.findByItemId(1L)).thenReturn(testInventories);
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(new Inventory());

        // Act
        Order result = orderService.saveOrder(testOrder);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.getPrice());
        verify(itemRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(inventoryRepository, times(1)).save(any(Inventory.class)); // Withdrawal created
    }

    @Test
    void testSaveOrder_ItemNotFound() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.saveOrder(testOrder);
        });

        assertEquals("Item not found with id: 1", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testSaveOrder_InsufficientStock() {
        // Arrange
        testOrder.setQty(20); // More than available stock (10)
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(inventoryRepository.findByItemId(1L)).thenReturn(testInventories);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.saveOrder(testOrder);
        });

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testUpdateOrder_Success() {
        // Arrange
        Order updatedOrder = new Order();
        updatedOrder.setItemId(1L);
        updatedOrder.setQty(3);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(inventoryRepository.findByItemId(1L)).thenReturn(testInventories);
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        Order result = orderService.updateOrder(1L, updatedOrder);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.getQty());
        assertEquals(5, result.getPrice());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testDeleteOrder_Success() {
        // Arrange
        when(orderRepository.existsById(1L)).thenReturn(true);
        doNothing().when(orderRepository).deleteById(1L);

        // Act
        orderService.deleteOrder(1L);

        // Assert
        verify(orderRepository, times(1)).existsById(1L);
        verify(orderRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteOrder_NotFound() {
        // Arrange
        when(orderRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.deleteOrder(999L);
        });

        assertEquals("Order not found with id: 999", exception.getMessage());
        verify(orderRepository, never()).deleteById(999L);
    }
}