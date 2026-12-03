package ua.edu.spring.shop;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopStoreTest {
    @Test
    void concurrentPurchasesNeverExceedAvailableStock() throws Exception {
        int initialStock = 100;
        int customerCount = 5;
        int attemptsPerCustomer = 30;
        ShopStore store = new ShopStore(initialStock);
        ExecutorService executor = Executors.newFixedThreadPool(customerCount);
        CountDownLatch ready = new CountDownLatch(customerCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();

        try {
            for (int customer = 0; customer < customerCount; customer++) {
                String customerName = "Покупець-" + customer;
                results.add(executor.submit(() -> {
                    ready.countDown();
                    assertTrue(start.await(5, TimeUnit.SECONDS));

                    int successful = 0;
                    for (int attempt = 0; attempt < attemptsPerCustomer; attempt++) {
                        try {
                            store.purchase(customerName, 1, 1);
                            successful++;
                        } catch (ShopStore.InsufficientStockException ignored) {
                        }
                    }
                    return successful;
                }));
            }

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();

            int successful = 0;
            for (Future<Integer> result : results) {
                successful += result.get(5, TimeUnit.SECONDS);
            }

            assertEquals(initialStock, successful);
            assertEquals(0, store.getProducts().get(0).getAvailable());
            assertEquals(initialStock, store.getPurchases().size());
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }
}
