
package com.texaco.station.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    // ==========================================
    // GROUP 1: PRODUCT CREATION AND VALIDATION
    // Pattern AAA
    // ==========================================

    @Test
    void shouldCreateProductWhenDataIsValid() {
        // Arrange
        String name = "Aceite";
        BigDecimal price = new BigDecimal("25000");
        int stock = 20;
        int minimumStock = 5;

        // Act
        Product product = new Product(
                name, price, stock, minimumStock
        );

        // Assert
        assertAll(
                () -> assertNotNull(product.getId()),
                () -> assertEquals(name, product.getName()),
                () -> assertEquals(price, product.getPrice()),
                () -> assertEquals(stock, product.getStock()),
                () -> assertEquals(
                        minimumStock, product.getMinimumStock()
                )
        );
    }

    @Test
    void shouldGenerateDifferentIdsForDifferentProducts() {
        // Arrange & Act
        Product firstProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        Product secondProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Assert
        assertNotEquals(
                firstProduct.getId(),
                secondProduct.getId()
        );
    }

    @Test
    void shouldRejectNullName() {
        // Arrange
        BigDecimal price = new BigDecimal("25000");

        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> new Product(null, price, 20, 5)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\n"})
    void shouldRejectBlankName(String invalidName) {
        // Arrange
        BigDecimal price = new BigDecimal("25000");

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new Product(invalidName, price, 20, 5)
        );
    }

    @Test
    void shouldTrimProductName() {
        // Arrange
        String name = "  Aceite  ";

        // Act
        Product product = new Product(
                name, new BigDecimal("25000"), 20, 5
        );

        // Assert
        assertEquals("Aceite", product.getName());
    }

    @Test
    void shouldRejectNullPrice() {
        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> new Product("Aceite", null, 20, 5)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-1", "-25000"})
    void shouldRejectNegativePrice(String invalidPrice) {
        // Arrange
        BigDecimal price = new BigDecimal(invalidPrice);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new Product("Aceite", price, 20, 5)
        );
    }

    @Test
    void shouldAcceptZeroPrice() {
        // Arrange
        BigDecimal price = BigDecimal.ZERO;

        // Act
        Product product = new Product(
                "Aceite", price, 20, 5
        );

        // Assert
        assertEquals(BigDecimal.ZERO, product.getPrice());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10, Integer.MIN_VALUE})
    void shouldRejectNegativeInitialStock(int invalidStock) {
        // Arrange
        BigDecimal price = new BigDecimal("25000");

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        "Aceite", price, invalidStock, 5
                )
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10, Integer.MIN_VALUE})
    void shouldRejectNegativeMinimumStock(int invalidMinimumStock) {
        // Arrange
        BigDecimal price = new BigDecimal("25000");

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        "Aceite", price, 20, invalidMinimumStock
                )
        );
    }

    @Test
    void shouldAcceptZeroInitialStock() {
        // Arrange & Act
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 0, 5
        );

        // Assert
        assertEquals(0, product.getStock());
    }

    @Test
    void shouldAcceptZeroMinimumStock() {
        // Arrange & Act
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 0
        );

        // Assert
        assertEquals(0, product.getMinimumStock());
    }

    // ==========================================
    // GROUP 2: STOCK INCREASE
    // ==========================================

    @Test
    void shouldIncreaseStockWhenQuantityIsValid() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        product.increaseStock(10);

        // Assert
        assertEquals(30, product.getStock());
    }

    @Test
    void shouldIncreaseStockByOneUnit() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        product.increaseStock(1);

        // Assert
        assertEquals(21, product.getStock());
    }

    @Test
    void shouldIncreaseStockWhenInitialStockIsZero() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 0, 5
        );

        // Act
        product.increaseStock(10);

        // Assert
        assertEquals(10, product.getStock());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10, Integer.MIN_VALUE})
    void shouldRejectInvalidIncreaseQuantity(int invalidQuantity) {
        // Arrange
        int initialStock = 20;

        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                initialStock,
                5
        );

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> product.increaseStock(invalidQuantity)
        );

        // Verify state consistency
        assertEquals(initialStock, product.getStock());
    }

    @Test
    void shouldAllowStockToReachIntegerMaxValue() {
        // Arrange
        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                Integer.MAX_VALUE - 1,
                5
        );

        // Act
        product.increaseStock(1);

        // Assert
        assertEquals(Integer.MAX_VALUE, product.getStock());
    }

    @Test
    void shouldRejectStockIncreaseWhenAlreadyAtIntegerMaxValue() {
        // Arrange
        int initialStock = Integer.MAX_VALUE;

        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                initialStock,
                5
        );

        // Act & Assert
        assertThrows(
                ArithmeticException.class,
                () -> product.increaseStock(1)
        );

        // Verify state consistency
        assertEquals(initialStock, product.getStock());
    }

    @Test
    void shouldRejectStockIncreaseWhenResultExceedsIntegerMaxValue() {
        // Arrange
        int initialStock = Integer.MAX_VALUE - 1;

        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                initialStock,
                5
        );

        // Act & Assert
        assertThrows(
                ArithmeticException.class,
                () -> product.increaseStock(2)
        );

        // Verify state consistency
        assertEquals(initialStock, product.getStock());
    }


    // ==========================================
    // GROUP 3: STOCK DECREASE
    // ==========================================

    @Test
    void shouldDecreaseStockWhenQuantityIsValid() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        product.decreaseStock(10);

        // Assert
        assertEquals(10, product.getStock());
    }

    @Test
    void shouldDecreaseStockByOneUnit() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        product.decreaseStock(1);

        // Assert
        assertEquals(19, product.getStock());
    }

    @Test
    void shouldAllowRemovingAllAvailableStock() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        product.decreaseStock(20);

        // Assert
        assertEquals(0, product.getStock());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10, Integer.MIN_VALUE})
    void shouldRejectInvalidDecreaseQuantity(int invalidQuantity) {
        // Arrange
        int initialStock = 20;

        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                initialStock,
                5
        );

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> product.decreaseStock(invalidQuantity)
        );

        // Verify state consistency
        assertEquals(initialStock, product.getStock());
    }

    @ParameterizedTest
    @ValueSource(ints = {21, 100, Integer.MAX_VALUE})
    void shouldRejectDecreaseWhenStockIsInsufficient(int quantity) {
        // Arrange
        int initialStock = 20;

        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                initialStock,
                5
        );

        // Act & Assert
        assertThrows(
                IllegalStateException.class,
                () -> product.decreaseStock(quantity)
        );

        // Verify state consistency
        assertEquals(initialStock, product.getStock());
    }

    @Test
    void shouldRejectDecreaseWhenStockIsZero() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 0, 5
        );

        // Act & Assert
        assertThrows(
                IllegalStateException.class,
                () -> product.decreaseStock(1)
        );

        // Verify state consistency
        assertEquals(0, product.getStock());
    }

    @Test
    void shouldAllowRemovingIntegerMaxValueUnits() {
        // Arrange
        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                Integer.MAX_VALUE,
                5
        );

        // Act
        product.decreaseStock(Integer.MAX_VALUE);

        // Assert
        assertEquals(0, product.getStock());
    }


    // ==========================================
    // GROUP 4: STATE CONSISTENCY AND REGRESSION
    // ==========================================

    @Test
    void shouldAccumulateMultipleStockIncreases() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        product.increaseStock(10);
        product.increaseStock(5);
        product.increaseStock(15);

        // Assert
        assertEquals(50, product.getStock());
    }

    @Test
    void shouldAccumulateMultipleStockDecreases() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        product.decreaseStock(5);
        product.decreaseStock(3);
        product.decreaseStock(2);

        // Assert
        assertEquals(10, product.getStock());
    }

    @Test
    void shouldMaintainCorrectStockAfterMixedOperations() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        product.increaseStock(15);
        product.decreaseStock(10);
        product.increaseStock(5);
        product.decreaseStock(8);

        // Assert
        assertEquals(22, product.getStock());
    }

    @Test
    void shouldAllowValidOperationsAfterRejectedOperations() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act & Assert: rejected increase
        assertThrows(
                IllegalArgumentException.class,
                () -> product.increaseStock(-5)
        );

        assertEquals(20, product.getStock());

        // Act & Assert: rejected decrease
        assertThrows(
                IllegalStateException.class,
                () -> product.decreaseStock(30)
        );

        assertEquals(20, product.getStock());

        // Act: valid operations
        product.increaseStock(10);
        product.decreaseStock(5);

        // Assert
        assertEquals(25, product.getStock());
    }

    @Test
    void shouldPreserveProductAttributesAfterStockOperations() {
        // Arrange
        String name = "Aceite";
        BigDecimal price = new BigDecimal("25000");
        int minimumStock = 5;

        Product product = new Product(
                name, price, 20, minimumStock
        );

        var originalId = product.getId();

        // Act
        product.increaseStock(10);
        product.decreaseStock(5);

        // Assert
        assertAll(
                () -> assertEquals(
                        originalId, product.getId()
                ),
                () -> assertEquals(
                        name, product.getName()
                ),
                () -> assertEquals(
                        price, product.getPrice()
                ),
                () -> assertEquals(
                        minimumStock, product.getMinimumStock()
                ),
                () -> assertEquals(
                        25, product.getStock()
                )
        );
    }


    // ==========================================
    // GROUP 5: LOW STOCK DETECTION
    // ==========================================

    @ParameterizedTest
    @CsvSource({
            "4, 5, true",
            "5, 5, true",
            "6, 5, false",
            "0, 5, true",
            "0, 0, true",
            "1, 0, false"
    })
    void shouldDetectLowStockCorrectly(
            int stock,
            int minimumStock,
            boolean expectedLowStock
    ) {
        // Arrange
        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                stock,
                minimumStock
        );

        // Act
        boolean actualLowStock = product.isLowStock();

        // Assert
        assertEquals(expectedLowStock, actualLowStock);
    }

    @Test
    void shouldBecomeLowStockAfterDecrease() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 10, 5
        );

        assertFalse(product.isLowStock());

        // Act
        product.decreaseStock(5);

        // Assert
        assertAll(
                () -> assertEquals(5, product.getStock()),
                () -> assertTrue(product.isLowStock())
        );
    }

    @Test
    void shouldRemainLowStockWhenIncreaseReachesMinimum() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 3, 5
        );

        assertTrue(product.isLowStock());

        // Act
        product.increaseStock(2);

        // Assert
        assertAll(
                () -> assertEquals(5, product.getStock()),
                () -> assertTrue(product.isLowStock())
        );
    }

    @Test
    void shouldStopBeingLowStockAfterReplenishment() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 5, 5
        );

        assertTrue(product.isLowStock());

        // Act
        product.increaseStock(1);

        // Assert
        assertAll(
                () -> assertEquals(6, product.getStock()),
                () -> assertFalse(product.isLowStock())
        );
    }


}
