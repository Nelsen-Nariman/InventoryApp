package com.example.inventoryapp.service;

import com.example.inventoryapp.entity.Inventory;
import com.example.inventoryapp.entity.Item;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private ItemService itemService;

    private Item testItem;
    private List<Inventory> testInventories;

    @BeforeEach
    void setUp() {
        testItem = new Item();
        testItem.setId(1L);
        testItem.setName("Pen");
        testItem.setPrice(5);

        testInventories = new ArrayList<>();
        Inventory inv1 = new Inventory();
        inv1.setId(1L);
        inv1.setItemId(1L);
        inv1.setQty(10);
        inv1.setType("T");
        testInventories.add(inv1);

        Inventory inv2 = new Inventory();
        inv2.setId(2L);
        inv2.setItemId(1L);
        inv2.setQty(3);
        inv2.setType("W");
        testInventories.add(inv2);
    }

    @Test
    void testGetAllItems_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<Item> items = List.of(testItem);
        Page<Item> itemPage = new PageImpl<>(items);

        List<Object[]> stockData = new ArrayList<>();
        stockData.add(new Object[]{1L, 7L});

        when(itemRepository.findAll(pageable)).thenReturn(itemPage);
        when(inventoryRepository.calculateStockByItem()).thenReturn(stockData);

        // Act
        Page<Item> result = itemService.getAllItems(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Pen", result.getContent().get(0).getName());
        verify(itemRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetItemById_Success() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(inventoryRepository.findByItemId(1L)).thenReturn(testInventories);

        // Act
        Item result = itemService.getItemById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Pen", result.getName());
        assertEquals(7, result.getRemainingStock()); // 10 - 3 = 7
        verify(itemRepository, times(1)).findById(1L);
        verify(inventoryRepository, times(1)).findByItemId(1L);
    }

    @Test
    void testGetItemById_NotFound() {
        // Arrange
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            itemService.getItemById(999L);
        });

        assertEquals("Item not found with id: 999", exception.getMessage());
        verify(itemRepository, times(1)).findById(999L);
    }

    @Test
    void testSaveItem_Success() {
        // Arrange
        when(itemRepository.save(any(Item.class))).thenReturn(testItem);

        // Act
        Item result = itemService.saveItem(testItem);

        // Assert
        assertNotNull(result);
        assertEquals("Pen", result.getName());
        assertEquals(5, result.getPrice());
        verify(itemRepository, times(1)).save(testItem);
    }

    @Test
    void testUpdateItem_Success() {
        // Arrange
        Item updatedItem = new Item();
        updatedItem.setName("Pen Updated");
        updatedItem.setPrice(7);

        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(itemRepository.save(any(Item.class))).thenReturn(testItem);

        // Act
        Item result = itemService.updateItem(1L, updatedItem);

        // Assert
        assertNotNull(result);
        assertEquals("Pen Updated", result.getName());
        assertEquals(7, result.getPrice());
        verify(itemRepository, times(1)).findById(1L);
        verify(itemRepository, times(1)).save(any(Item.class));
    }

    @Test
    void testUpdateItem_NotFound() {
        // Arrange
        Item updatedItem = new Item();
        updatedItem.setName("Pen Updated");

        when(itemRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            itemService.updateItem(999L, updatedItem);
        });

        assertEquals("Item not found with id: 999", exception.getMessage());
    }

    @Test
    void testDeleteItem_Success() {
        // Arrange
        when(itemRepository.existsById(1L)).thenReturn(true);
        doNothing().when(itemRepository).deleteById(1L);

        // Act
        itemService.deleteItem(1L);

        // Assert
        verify(itemRepository, times(1)).existsById(1L);
        verify(itemRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteItem_NotFound() {
        // Arrange
        when(itemRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            itemService.deleteItem(999L);
        });

        assertEquals("Item not found with id: 999", exception.getMessage());
        verify(itemRepository, times(1)).existsById(999L);
        verify(itemRepository, never()).deleteById(999L);
    }
}