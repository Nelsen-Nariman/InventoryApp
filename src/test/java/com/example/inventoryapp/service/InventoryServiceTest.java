package com.example.inventoryapp.service;

import com.example.inventoryapp.entity.Inventory;
import com.example.inventoryapp.repository.InventoryRepository;
import com.example.inventoryapp.repository.ItemRepository;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Inventory testInventory;

    @BeforeEach
    void setUp() {
        testInventory = new Inventory();
        testInventory.setId(1L);
        testInventory.setItemId(1L);
        testInventory.setQty(10);
        testInventory.setType("T");
    }

    @Test
    void testGetAllInventories_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<Inventory> inventories = List.of(testInventory);
        Page<Inventory> inventoryPage = new PageImpl<>(inventories);

        when(inventoryRepository.findAll(pageable)).thenReturn(inventoryPage);

        // Act
        Page<Inventory> result = inventoryService.getAllInventories(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(10, result.getContent().get(0).getQty());
        verify(inventoryRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetInventoryById_Success() {
        // Arrange
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testInventory));

        // Act
        Inventory result = inventoryService.getInventoryById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(10, result.getQty());
        assertEquals("T", result.getType());
        verify(inventoryRepository, times(1)).findById(1L);
    }

    @Test
    void testGetInventoryById_NotFound() {
        // Arrange
        when(inventoryRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            inventoryService.getInventoryById(999L);
        });

        assertEquals("Inventory not found with id: 999", exception.getMessage());
    }

    @Test
    void testSaveInventory_Success() {
        // Arrange
        when(itemRepository.existsById(1L)).thenReturn(true);
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(testInventory);

        // Act
        Inventory result = inventoryService.saveInventory(testInventory);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.getQty());
        assertEquals("T", result.getType());
        verify(itemRepository, times(1)).existsById(1L);
        verify(inventoryRepository, times(1)).save(testInventory);
    }

    @Test
    void testSaveInventory_ItemNotFound() {
        // Arrange
        when(itemRepository.existsById(1L)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            inventoryService.saveInventory(testInventory);
        });

        assertEquals("Item not found with id: 1", exception.getMessage());
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void testSaveInventory_InvalidType() {
        // Arrange
        testInventory.setType("X"); // Invalid type
        when(itemRepository.existsById(1L)).thenReturn(true);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            inventoryService.saveInventory(testInventory);
        });

        assertEquals("Type must be 'T' (Top Up) or 'W' (Withdrawal)", exception.getMessage());
    }

    @Test
    void testUpdateInventory_Success() {
        // Arrange
        Inventory updatedInventory = new Inventory();
        updatedInventory.setItemId(1L);
        updatedInventory.setQty(20);
        updatedInventory.setType("W");

        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testInventory));
        when(itemRepository.existsById(1L)).thenReturn(true);
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(testInventory);

        // Act
        Inventory result = inventoryService.updateInventory(1L, updatedInventory);

        // Assert
        assertNotNull(result);
        assertEquals(20, result.getQty());
        assertEquals("W", result.getType());
        verify(inventoryRepository, times(1)).findById(1L);
        verify(inventoryRepository, times(1)).save(any(Inventory.class));
    }

    @Test
    void testDeleteInventory_Success() {
        // Arrange
        when(inventoryRepository.existsById(1L)).thenReturn(true);
        doNothing().when(inventoryRepository).deleteById(1L);

        // Act
        inventoryService.deleteInventory(1L);

        // Assert
        verify(inventoryRepository, times(1)).existsById(1L);
        verify(inventoryRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteInventory_NotFound() {
        // Arrange
        when(inventoryRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            inventoryService.deleteInventory(999L);
        });

        assertEquals("Inventory not found with id: 999", exception.getMessage());
        verify(inventoryRepository, never()).deleteById(999L);
    }
}