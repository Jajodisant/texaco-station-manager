package com.texaco.station;

import com.texaco.station.application.exception.ProductNotFoundException;
import com.texaco.station.application.service.ProductService;
import com.texaco.station.domain.model.Product;
import com.texaco.station.domain.repository.ProductRepository;
import com.texaco.station.infrastructure.persistence.InMemoryProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {

        String banner = """
                ============================
                | "TEXACO STATION MANAGER" |""";
        System.out.println(banner);
        System.out.println("----------------------------");
        System.out.println("| Service station started. |");
        System.out.println("| Java version: 17         |");
        System.out.println("============================");

        // Composition Root
        ProductRepository repository = new InMemoryProductRepository();
        ProductService service = new ProductService(repository);

        // 1. Register products
        Product aceite = service.registerProduct("Aceite",
                new BigDecimal("25000"),
                20,
                5);
        Product refrigerante = service.registerProduct("Refrigerante",
                new BigDecimal("18000"),
                8,
                3);
        Product parabrisa = service.registerProduct("Parabrisa",
                new BigDecimal("38000"),
                7,
                2);
        Product llanta = service.registerProduct("Llanta Micheline",
                new BigDecimal("450000"),
                5,
                2);
        Product retrovisor = service.registerProduct("Retrovisor",
                new BigDecimal("15000"),
                15,
                5);

        System.out.println();

        // 2. List products
        System.out.println("    >>>List Products.");
        service.listProducts().forEach(p ->
                System.out.printf("         * %s $%s (Stock: %d/%d)%n",
                        p.getName(),
                        p.getPrice(),
                        p.getStock(),
                        p.getMinimumStock()
                )
        );

        // 3. Find product (aceite)
        Product foundProduct = service.findProductById(aceite.getId());
        System.out.printf("    >>>Found Product:\n" + "         * %s%n         * $%s%n",
                foundProduct.getName(),
                foundProduct.getPrice()
        );

        // 4. Increase stock (aceite)
        System.out.println("    >>>Increase " + aceite.getName() + " stack 10 units");
        service.increaseStock(aceite.getId(), 10);
        System.out.println("         * Ahora hay: " + aceite.getStock() + " units");

        // 4. Increase stock (parabrisas)
        System.out.println("    >>>Increase " + parabrisa.getName() + " stack 5 units");
        service.increaseStock(parabrisa.getId(), 5);
        System.out.println("         * Ahora hay: " + parabrisa.getStock() + " units");

        // 5. Decrease stock (aceite)
        System.out.println("    >>>Decrease " + aceite.getName() + " stack 26 units");
        service.decreaseStock(aceite.getId(), 26);
        System.out.println("         * Ahora hay: " + aceite.getStock() + " units");

        // 6. Low stock
        System.out.println("    >>>Products low stock");
        service.findLowStockProducts().forEach(
                p -> System.out.printf("         * %s - stock: %d / (minim: %d)%n",
                        p.getName(),
                        p.getStock(),
                        p.getMinimumStock()
                )
        );

        // 7. Insufficient stock (aceite)
        System.out.println("    >>>Remove units from insufficient stock.");
        try {
            service.decreaseStock(aceite.getId(), 12);
        } catch (IllegalStateException e) {
            System.out.println("         * No se puede retirar más unidades que las disponibles: "
                    + e.getMessage()
            );
        }

        // 8. Unknown product
        System.out.println("    >>>Unknown product.");
        try {
            UUID uuidRandom = UUID.randomUUID();
            service.findProductById(uuidRandom);
        } catch (ProductNotFoundException e) {
            System.out.println("         * Producto desconocido:\n         * " + e.getMessage());
        }

        // 9. Remove product
        System.out.println("    >>>Remove product.");
        service.removeProduct(aceite.getId());
        System.out.println("         * " + aceite.getName() + " deleted: True");

        // 10. Remove nonexistent product
        System.out.println("    >>>Remove nonexistent product.");
        try {
            service.removeProduct(aceite.getId());
        } catch (ProductNotFoundException e) {
            System.out.println("         * El producto ya fue eliminado o no existe: \n         * "
                    + e.getMessage()
            );
        }

    }
}
