package ua.edu.spring.shop;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ShopStore {
    private final Map<Integer, Product> products = new LinkedHashMap<>();
    private final List<Purchase> purchases = new ArrayList<>();
    private long nextPurchaseId = 1;

    public ShopStore() {
        this(10);
    }

    ShopStore(int initialStock) {
        if (initialStock < 0) {
            throw new IllegalArgumentException("Initial stock cannot be negative");
        }

        products.put(1, new Product(1, "Навушники", new BigDecimal("1299.00"), initialStock));
        products.put(2, new Product(2, "Клавіатура", new BigDecimal("1899.00"), initialStock));
        products.put(3, new Product(3, "Комп'ютерна миша", new BigDecimal("749.00"), initialStock));
    }

    public synchronized List<Product> getProducts() {
        return List.copyOf(products.values());
    }

    public synchronized List<Purchase> getPurchases() {
        return List.copyOf(purchases);
    }

    public synchronized Purchase purchase(String customerName, int productId, int quantity)
            throws UnknownProductException, InsufficientStockException {
        String customer = customerName == null ? "" : customerName.trim();
        if (customer.isEmpty() || customer.length() > 100) {
            throw new IllegalArgumentException("Customer name must contain 1 to 100 characters");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Product product = products.get(productId);
        if (product == null) {
            throw new UnknownProductException(productId);
        }
        if (product.getAvailable() < quantity) {
            throw new InsufficientStockException(product.getAvailable());
        }

        Purchase purchase = new Purchase(
                nextPurchaseId++,
                customer,
                product.getName(),
                product.getPrice(),
                quantity,
                LocalDateTime.now()
        );
        products.put(productId, product.withAvailable(product.getAvailable() - quantity));
        purchases.add(purchase);
        return purchase;
    }

    public static final class Product {
        private final int id;
        private final String name;
        private final BigDecimal price;
        private final int available;

        private Product(int id, String name, BigDecimal price, int available) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.available = available;
        }

        private Product withAvailable(int newAvailable) {
            return new Product(id, name, price, newAvailable);
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public int getAvailable() {
            return available;
        }
    }

    public static final class Purchase {
        private final long id;
        private final String customerName;
        private final String productName;
        private final BigDecimal unitPrice;
        private final int quantity;
        private final LocalDateTime createdAt;

        private Purchase(
                long id,
                String customerName,
                String productName,
                BigDecimal unitPrice,
                int quantity,
                LocalDateTime createdAt) {
            this.id = id;
            this.customerName = customerName;
            this.productName = productName;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
            this.createdAt = createdAt;
        }

        public long getId() {
            return id;
        }

        public String getCustomerName() {
            return customerName;
        }

        public String getProductName() {
            return productName;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public int getQuantity() {
            return quantity;
        }

        public BigDecimal getTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }

    public static final class UnknownProductException extends Exception {
        private final int productId;

        private UnknownProductException(int productId) {
            super("Product " + productId + " does not exist.");
            this.productId = productId;
        }

        public int getProductId() {
            return productId;
        }
    }

    public static final class InsufficientStockException extends Exception {
        private final int available;

        private InsufficientStockException(int available) {
            super("Not enough items in stock.");
            this.available = available;
        }

        public int getAvailable() {
            return available;
        }
    }
}
