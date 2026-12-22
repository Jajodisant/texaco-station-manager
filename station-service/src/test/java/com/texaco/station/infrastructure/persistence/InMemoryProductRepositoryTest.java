package com.texaco.station.infrastructure.persistence;

import com.texaco.station.domain.model.Product;
import com.texaco.station.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryProductRepositoryTest {

    private ProductRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository();
    }

    // ==========================================
    // GROUP 1: INITIAL STATE AND ISOLATION
    // ==========================================

    @Test
    void shouldStartWithEmptyRepository() {
        // Act
        var products = repository.findAll();

        // Assert
        assertTrue(products.isEmpty());
    }

    @Test
    void shouldKeepRepositoryInstancesIndependent() {
        // Arrange
        ProductRepository anotherRepository =
                new InMemoryProductRepository();

        Product product = new Product(
                "Aceite",
                new BigDecimal("25000"),
                20,
                5
        );

        // Act
        repository.save(product);

        // Assert
        assertAll(
                () -> assertEquals(
                        1, repository.findAll().size()
                ),
                () -> assertTrue(
                        repository.findById(product.getId()).isPresent()
                ),
                () -> assertTrue(
                        anotherRepository.findAll().isEmpty()
                ),
                () -> assertTrue(
                        anotherRepository.findById(product.getId()).isEmpty()
                )
        );
    }

    // ==========================================
    // GROUP 2: SAVE OPERATIONS
    // ==========================================

    @Test
    void shouldSaveValidProduct() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        repository.save(product);

        // Assert
        assertAll(
                () -> assertEquals(
                        1, repository.findAll().size()
                ),
                () -> assertSame(
                        product,
                        repository.findById(product.getId())
                                .orElseThrow()
                )
        );
    }

    @Test
    void shouldReturnSavedProduct() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        // Act
        Product savedProduct = repository.save(product);

        // Assert
        assertSame(product, savedProduct);
    }

    @Test
    void shouldSaveMultipleProducts() {
        // Arrange
        Product firstProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        Product secondProduct = new Product(
                "Refrigerante", new BigDecimal("18000"), 15, 3
        );

        Product thirdProduct = new Product(
                "Filtro", new BigDecimal("35000"), 10, 2
        );

        // Act
        repository.save(firstProduct);
        repository.save(secondProduct);
        repository.save(thirdProduct);

        // Assert
        var products = repository.findAll();

        assertAll(
                () -> assertEquals(3, products.size()),
                () -> assertTrue(products.contains(firstProduct)),
                () -> assertTrue(products.contains(secondProduct)),
                () -> assertTrue(products.contains(thirdProduct))
        );
    }

    @Test
    void shouldNotDuplicateProductWhenSavingSameId() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        repository.save(product);

        // Act
        repository.save(product);

        // Assert
        assertAll(
                () -> assertEquals(
                        1, repository.findAll().size()
                ),
                () -> assertSame(
                        product,
                        repository.findById(product.getId())
                                .orElseThrow()
                )
        );
    }

    @Test
    void shouldSaveUpdatedProductState() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        repository.save(product);
        product.increaseStock(10);

        // Act
        repository.save(product);

        // Assert
        Product storedProduct = repository
                .findById(product.getId())
                .orElseThrow();

        assertAll(
                () -> assertEquals(30, storedProduct.getStock()),
                () -> assertEquals(
                        product.getId(), storedProduct.getId()
                ),
                () -> assertEquals(
                        1, repository.findAll().size()
                )
        );
    }

    @Test
    void shouldRejectNullProduct() {
        // Arrange
        Product existingProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        repository.save(existingProduct);

        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );

        // Verify state consistency
        assertAll(
                () -> assertEquals(
                        1, repository.findAll().size()
                ),
                () -> assertSame(
                        existingProduct,
                        repository.findById(existingProduct.getId())
                                .orElseThrow()
                )
        );
    }


    // ==========================================
    // GROUP 3: FIND BY ID OPERATIONS
    // ==========================================

    @Test
    void shouldFindExistingProductById() {
        // Arrange
        Product firstProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        Product secondProduct = new Product(
                "Filtro", new BigDecimal("35000"), 10, 2
        );

        repository.save(firstProduct);
        repository.save(secondProduct);

        // Act
        Optional<Product> result =
                repository.findById(secondProduct.getId());

        // Assert
        assertAll(
                () -> assertTrue(result.isPresent()),
                () -> assertSame(
                        secondProduct, result.orElseThrow()
                )
        );
    }

    @Test
    void shouldReturnEmptyOptionalWhenProductDoesNotExist() {
        // Arrange
        Product existingProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        Product unsavedProduct = new Product(
                "Filtro", new BigDecimal("35000"), 10, 2
        );

        repository.save(existingProduct);

        UUID unknownId = unsavedProduct.getId();

        // Act
        Optional<Product> result =
                repository.findById(unknownId);

        // Assert
        assertAll(
                () -> assertTrue(result.isEmpty()),
                () -> assertEquals(
                        1, repository.findAll().size()
                )
        );
    }

    @Test
    void shouldRejectNullIdWhenFindingProduct() {
        // Arrange
        Product existingProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        repository.save(existingProduct);

        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> repository.findById(null)
        );

        // Verify state consistency
        assertAll(
                () -> assertEquals(
                        1, repository.findAll().size()
                ),
                () -> assertSame(
                        existingProduct,
                        repository.findById(existingProduct.getId())
                                .orElseThrow()
                )
        );
    }


    // ==========================================
    // GROUP 4: FIND ALL OPERATIONS
    // ==========================================

    @Test
    void shouldReturnAllStoredProducts() {
        // Arrange
        Product firstProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        Product secondProduct = new Product(
                "Filtro", new BigDecimal("35000"), 10, 2
        );

        Product thirdProduct = new Product(
                "Refrigerante", new BigDecimal("18000"), 15, 3
        );

        repository.save(firstProduct);
        repository.save(secondProduct);
        repository.save(thirdProduct);

        // Act
        List<Product> products = repository.findAll();

        // Assert
        assertAll(
                () -> assertEquals(3, products.size()),
                () -> assertTrue(products.containsAll(
                        List.of(
                                firstProduct,
                                secondProduct,
                                thirdProduct
                        )
                ))
        );
    }

    @Test
    void shouldReturnEmptyListAfterRemovingAllProducts() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        repository.save(product);
        repository.deleteById(product.getId());

        // Act
        List<Product> products = repository.findAll();

        // Assert
        assertTrue(products.isEmpty());
    }

    @Test
    void shouldReturnUnmodifiableProductList() {
        // Arrange
        Product existingProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        Product anotherProduct = new Product(
                "Filtro", new BigDecimal("35000"), 10, 2
        );

        repository.save(existingProduct);

        List<Product> products = repository.findAll();

        // Act & Assert
        assertAll(
                () -> assertThrows(
                        UnsupportedOperationException.class,
                        () -> products.add(anotherProduct)
                ),
                () -> assertThrows(
                        UnsupportedOperationException.class,
                        () -> products.remove(existingProduct)
                ),
                () -> assertThrows(
                        UnsupportedOperationException.class,
                        () -> products.set(0, anotherProduct)
                ),
                () -> assertThrows(
                        UnsupportedOperationException.class,
                        products::clear
                )
        );

        // Verify state consistency
        assertAll(
                () -> assertEquals(1, products.size()),
                () -> assertEquals(
                        1, repository.findAll().size()
                ),
                () -> assertSame(
                        existingProduct,
                        repository.findById(existingProduct.getId())
                                .orElseThrow()
                )
        );
    }

    @Test
    void shouldReturnSnapshotOfStoredProducts() {
        // Arrange
        Product firstProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        Product secondProduct = new Product(
                "Filtro", new BigDecimal("35000"), 10, 2
        );

        repository.save(firstProduct);

        List<Product> originalSnapshot = repository.findAll();

        // Act
        repository.save(secondProduct);

        List<Product> updatedSnapshot = repository.findAll();

        // Assert
        assertAll(
                () -> assertEquals(1, originalSnapshot.size()),
                () -> assertTrue(
                        originalSnapshot.contains(firstProduct)
                ),
                () -> assertFalse(
                        originalSnapshot.contains(secondProduct)
                ),
                () -> assertEquals(2, updatedSnapshot.size()),
                () -> assertTrue(updatedSnapshot.containsAll(
                        List.of(firstProduct, secondProduct)
                ))
        );
    }


    // ==========================================
    // GROUP 5: DELETE BY ID OPERATIONS
    // ==========================================

    @Test
    void shouldDeleteExistingProduct() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        repository.save(product);

        // Act
        boolean deleted = repository.deleteById(product.getId());

        // Assert
        assertAll(
                () -> assertTrue(deleted),
                () -> assertTrue(
                        repository.findById(product.getId()).isEmpty()
                ),
                () -> assertTrue(repository.findAll().isEmpty())
        );
    }

    @Test
    void shouldReturnFalseWhenDeletingNonExistingProduct() {
        // Arrange
        Product existingProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        Product unsavedProduct = new Product(
                "Filtro", new BigDecimal("35000"), 10, 2
        );

        repository.save(existingProduct);

        // Act
        boolean deleted = repository.deleteById(
                unsavedProduct.getId()
        );

        // Assert
        assertAll(
                () -> assertFalse(deleted),
                () -> assertEquals(
                        1, repository.findAll().size()
                ),
                () -> assertSame(
                        existingProduct,
                        repository.findById(existingProduct.getId())
                                .orElseThrow()
                )
        );
    }

    @Test
    void shouldReturnFalseWhenDeletingSameProductTwice() {
        // Arrange
        Product product = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        repository.save(product);

        // Act
        boolean firstDeletion =
                repository.deleteById(product.getId());

        boolean secondDeletion =
                repository.deleteById(product.getId());

        // Assert
        assertAll(
                () -> assertTrue(firstDeletion),
                () -> assertFalse(secondDeletion),
                () -> assertTrue(
                        repository.findById(product.getId()).isEmpty()
                ),
                () -> assertTrue(repository.findAll().isEmpty())
        );
    }

    @Test
    void shouldRejectNullIdWhenDeletingProduct() {
        // Arrange
        Product existingProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        repository.save(existingProduct);

        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> repository.deleteById(null)
        );

        // Verify state consistency
        assertAll(
                () -> assertEquals(
                        1, repository.findAll().size()
                ),
                () -> assertSame(
                        existingProduct,
                        repository.findById(existingProduct.getId())
                                .orElseThrow()
                )
        );
    }

    @Test
    void shouldNotAffectOtherProductsWhenDeletingProduct() {
        // Arrange
        Product firstProduct = new Product(
                "Aceite", new BigDecimal("25000"), 20, 5
        );

        Product secondProduct = new Product(
                "Filtro", new BigDecimal("35000"), 10, 2
        );

        Product thirdProduct = new Product(
                "Refrigerante", new BigDecimal("18000"), 15, 3
        );

        repository.save(firstProduct);
        repository.save(secondProduct);
        repository.save(thirdProduct);

        // Act
        boolean deleted =
                repository.deleteById(secondProduct.getId());

        // Assert
        assertAll(
                () -> assertTrue(deleted),
                () -> assertEquals(
                        2, repository.findAll().size()
                ),
                () -> assertTrue(
                        repository.findById(secondProduct.getId())
                                .isEmpty()
                ),
                () -> assertSame(
                        firstProduct,
                        repository.findById(firstProduct.getId())
                                .orElseThrow()
                ),
                () -> assertSame(
                        thirdProduct,
                        repository.findById(thirdProduct.getId())
                                .orElseThrow()
                )
        );
    }


}
