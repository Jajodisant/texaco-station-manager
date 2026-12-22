
package com.texaco.station.application.service;

import com.texaco.station.application.exception.ProductNotFoundException;
import com.texaco.station.domain.model.Product;
import com.texaco.station.domain.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    // ==========================================
    // GROUP 1: CONSTRUCTOR AND DEPENDENCY INJECTION
    // ==========================================

    @Test
    void shouldCreateServiceWithValidRepository() {
        // Act
        ProductService service = assertDoesNotThrow(
                () -> new ProductService(productRepository)
        );

        // Assert
        assertNotNull(service);
    }

    @Test
    void shouldRejectNullRepository() {
        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> new ProductService(null)
        );
    }

    // ==========================================
    // GROUP 2: REGISTER PRODUCT
    // ==========================================

    @Test
    void shouldRegisterValidProduct() {
        // Arrange
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        // Act
        Product result = productService.registerProduct(
                "Aceite",
                new BigDecimal("25000"),
                20,
                5
        );

        // Assert
        assertNotNull(result);

        verify(productRepository, times(1))
                .save(result);
    }

    @Test
    void shouldSendCorrectProductAttributesToRepository() {
        // Arrange
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        // Act
        productService.registerProduct(
                "Aceite",
                new BigDecimal("25000"),
                20,
                5
        );

        // Assert
        verify(productRepository).save(captor.capture());

        Product capturedProduct = captor.getValue();

        assertAll(
                () -> assertNotNull(capturedProduct.getId()),
                () -> assertEquals(
                        "Aceite", capturedProduct.getName()
                ),
                () -> assertEquals(
                        new BigDecimal("25000"),
                        capturedProduct.getPrice()
                ),
                () -> assertEquals(
                        20, capturedProduct.getStock()
                ),
                () -> assertEquals(
                        5, capturedProduct.getMinimumStock()
                )
        );
    }

    @Test
    void shouldReturnProductProvidedByRepository() {
        // Arrange
        Product savedProduct = new Product(
                "Aceite",
                new BigDecimal("25000"),
                20,
                5
        );

        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        // Act
        Product result = productService.registerProduct(
                "Aceite",
                new BigDecimal("25000"),
                20,
                5
        );

        // Assert
        assertSame(savedProduct, result);

        verify(productRepository, times(1))
                .save(any(Product.class));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidProductArguments")
    void shouldNotSaveProductWhenDataIsInvalid(
            String scenario,
            String name,
            BigDecimal price,
            int stock,
            int minimumStock,
            Class<? extends Throwable> expectedException
    ) {
        // Act & Assert
        assertThrows(
                expectedException,
                () -> productService.registerProduct(
                        name,
                        price,
                        stock,
                        minimumStock
                )
        );

        verify(productRepository, never()).save(any());
    }

    private static Stream<Arguments> invalidProductArguments() {
        return Stream.of(
                Arguments.of(
                        "Null name",
                        null,
                        new BigDecimal("25000"),
                        20,
                        5,
                        NullPointerException.class
                ),
                Arguments.of(
                        "Blank name",
                        "   ",
                        new BigDecimal("25000"),
                        20,
                        5,
                        IllegalArgumentException.class
                ),
                Arguments.of(
                        "Null price",
                        "Aceite",
                        null,
                        20,
                        5,
                        NullPointerException.class
                ),
                Arguments.of(
                        "Negative price",
                        "Aceite",
                        new BigDecimal("-1"),
                        20,
                        5,
                        IllegalArgumentException.class
                ),
                Arguments.of(
                        "Negative stock",
                        "Aceite",
                        new BigDecimal("25000"),
                        -1,
                        5,
                        IllegalArgumentException.class
                ),
                Arguments.of(
                        "Negative minimum stock",
                        "Aceite",
                        new BigDecimal("25000"),
                        20,
                        -1,
                        IllegalArgumentException.class
                )
        );
    }

    // ==========================================
    // GROUP 3: FIND PRODUCT
    // ==========================================

    @Test
    void shouldFindExistingProductById() {
        // Arrange
        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                20,
                5
        );

        UUID productId = product.getId();

        when(productRepository.findById(eq(productId)))
                .thenReturn(Optional.of(product));

        // Act
        Product result = productService.findProductById(
                productId
        );

        // Assert
        assertSame(product, result);

        verify(productRepository, times(1))
                .findById(eq(productId));

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {
        // Arrange
        UUID unknownId = UUID.randomUUID();

        when(productRepository.findById(eq(unknownId)))
                .thenReturn(Optional.empty());

        // Act
        ProductNotFoundException exception = assertThrows(
                ProductNotFoundException.class,
                () -> productService.findProductById(unknownId)
        );

        // Assert
        assertEquals(
                "Product not found with id: " + unknownId,
                exception.getMessage()
        );

        verify(productRepository, times(1))
                .findById(eq(unknownId));

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldRejectNullIdWithoutConsultingRepository() {
        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> productService.findProductById(null)
        );

        verifyNoInteractions(productRepository);
    }

    // ==========================================
    // GROUP 4: LIST PRODUCTS
    // ==========================================

    @Test
    void shouldReturnAllProductsFromRepository() {
        // Arrange
        Product firstProduct = new Product(
                "Aceite",
                new BigDecimal("25000"),
                20,
                5
        );

        Product secondProduct = new Product(
                "Filtro",
                new BigDecimal("35000"),
                10,
                2
        );

        Product thirdProduct = new Product(
                "Refrigerante",
                new BigDecimal("18000"),
                15,
                3
        );

        List<Product> expectedProducts = List.of(
                firstProduct,
                secondProduct,
                thirdProduct
        );

        when(productRepository.findAll())
                .thenReturn(expectedProducts);

        // Act
        List<Product> result = productService.listProducts();

        // Assert
        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(3, result.size()),
                () -> assertEquals(expectedProducts, result)
        );

        verify(productRepository, times(1)).findAll();
        verify(productRepository, never()).save(any());
        verify(productRepository, never()).deleteById(any());
    }

    @Test
    void shouldReturnEmptyListWhenNoProductsExist() {
        // Arrange
        when(productRepository.findAll())
                .thenReturn(List.of());

        // Act
        List<Product> result = productService.listProducts();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(productRepository, times(1)).findAll();
        verify(productRepository, never()).save(any());
        verify(productRepository, never()).deleteById(any());
    }

    // ==========================================
    // GROUP 5: REMOVE PRODUCT
    // ==========================================

    @Test
    void shouldRemoveExistingProduct() {
        // Arrange
        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                20,
                5
        );

        UUID productId = product.getId();

        when(productRepository.deleteById(productId))
                .thenReturn(true);

        // Act & Assert
        assertDoesNotThrow(
                () -> productService.removeProduct(productId)
        );

        verify(productRepository, times(1))
                .deleteById(productId);

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenRemovingNonExistingProduct() {
        // Arrange
        UUID unknownId = UUID.randomUUID();

        when(productRepository.deleteById(unknownId))
                .thenReturn(false);

        // Act
        ProductNotFoundException exception = assertThrows(
                ProductNotFoundException.class,
                () -> productService.removeProduct(unknownId)
        );

        // Assert
        assertEquals(
                "Product not found with id: " + unknownId,
                exception.getMessage()
        );

        verify(productRepository, times(1))
                .deleteById(unknownId);

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldRejectNullIdWhenRemovingProduct() {
        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> productService.removeProduct(null)
        );

        verifyNoInteractions(productRepository);
    }
}
