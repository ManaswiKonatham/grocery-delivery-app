package com.grocery.service;

import com.grocery.dto.ProductDTO;
import com.grocery.entity.Product;
import com.grocery.exception.ResourceNotFoundException;
import com.grocery.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private ProductDTO productDTO;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Tomato");
        product.setCategory("Vegetables");
        product.setPrice(BigDecimal.valueOf(40.00));
        product.setStockQuantity(100);

        productDTO = new ProductDTO();
        productDTO.setId(1L);
        productDTO.setName("Tomato");
        productDTO.setCategory("Vegetables");
        productDTO.setPrice(BigDecimal.valueOf(40.00));
        productDTO.setStockQuantity(100);
    }

    // Test: Add Product
    @Test
    void testAddProduct_Success() {
        when(modelMapper.map(productDTO, Product.class))
            .thenReturn(product);
        when(productRepository.save(product))
            .thenReturn(product);
        when(modelMapper.map(product, ProductDTO.class))
            .thenReturn(productDTO);

        ProductDTO result = productService.addProduct(productDTO);

        assertNotNull(result);
        assertEquals("Tomato", result.getName());
        assertEquals("Vegetables", result.getCategory());
        verify(productRepository, times(1)).save(product);
    }

    // Test: Get All Products
    @Test
    void testGetAllProducts_Success() {
        when(productRepository.findAll())
            .thenReturn(Arrays.asList(product));
        when(modelMapper.map(product, ProductDTO.class))
            .thenReturn(productDTO);

        List<ProductDTO> result = productService.getAllProducts();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1)).findAll();
    }

    // Test: Get Product By ID - Success
    @Test
    void testGetProductById_Success() {
        when(productRepository.findById(1L))
            .thenReturn(Optional.of(product));
        when(modelMapper.map(product, ProductDTO.class))
            .thenReturn(productDTO);

        ProductDTO result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Tomato", result.getName());
    }

    // Test: Get Product By ID - Not Found
    @Test
    void testGetProductById_NotFound() {
        when(productRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            productService.getProductById(99L);
        });
    }

    // Test: Get Products By Category
    @Test
    void testGetProductsByCategory_Success() {
        when(productRepository.findByCategory("Vegetables"))
            .thenReturn(Arrays.asList(product));
        when(modelMapper.map(product, ProductDTO.class))
            .thenReturn(productDTO);

        List<ProductDTO> result = 
            productService.getProductsByCategory("Vegetables");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Vegetables", result.get(0).getCategory());
    }

    // Test: Search Products By Name
    @Test
    void testSearchProductsByName_Success() {
        when(productRepository.findByNameContainingIgnoreCase("tom"))
            .thenReturn(Arrays.asList(product));
        when(modelMapper.map(product, ProductDTO.class))
            .thenReturn(productDTO);

        List<ProductDTO> result = 
            productService.searchProductsByName("tom");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Tomato", result.get(0).getName());
    }

    // Test: Delete Product - Success
    @Test
    void testDeleteProduct_Success() {
        when(productRepository.findById(1L))
            .thenReturn(Optional.of(product));
        doNothing().when(productRepository).deleteById(1L);

        assertDoesNotThrow(() -> productService.deleteProduct(1L));
        verify(productRepository, times(1)).deleteById(1L);
    }

    // Test: Delete Product - Not Found
    @Test
    void testDeleteProduct_NotFound() {
        when(productRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            productService.deleteProduct(99L);
        });
    }
}