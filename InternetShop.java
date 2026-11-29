import java.util.ArrayList;
import java.util.List;

public class InternetShop {
    public static void main(String[] args) throws InterruptedException {
        runScenario("Без синхронізації", false);
        System.out.println();
        runScenario("Із синхронізацією", true);
    }

    private static void runScenario(String title, boolean synchronizedAccess) throws InterruptedException {
        int initialStock = 100;
        int customerCount = 5;
        int attemptsPerCustomer = 30;

        Stock stock = synchronizedAccess
                ? new SynchronizedStock(initialStock)
                : new UnsynchronizedStock(initialStock);

        List<Customer> customers = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        for (int i = 1; i <= customerCount; i++) {
            Customer customer = new Customer("Клієнт-" + i, attemptsPerCustomer, stock);
            customers.add(customer);
            Thread thread = new Thread(customer, "Клієнт-" + i);
            threads.add(thread);
        }

        System.out.println(title);
        System.out.println("Початковий запас: " + initialStock);

        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        int successful = 0;
        int failed = 0;
        for (Customer customer : customers) {
            successful += customer.getSuccessfulPurchases();
            failed += customer.getFailedPurchases();

            System.out.printf(
                    "%s: успішно придбано = %d, невдалих спроб = %d%n",
                    customer.getName(),
                    customer.getSuccessfulPurchases(),
                    customer.getFailedPurchases()
            );
        }

        System.out.println("Усього успішних покупок: " + successful);
        System.out.println("Усього невдалих спроб: " + failed);
        System.out.println("Залишок товару: " + stock.getAvailable());

        int expectedRemaining = Math.max(0, initialStock - successful);
        if (stock.getAvailable() != expectedRemaining) {
            System.out.println("Результат може відрізнятися через стан гонитви");
        }
    }

    interface Stock {
        boolean purchase();
        int getAvailable();
    }

    static class UnsynchronizedStock implements Stock {
        private int available;

        UnsynchronizedStock(int available) {
            this.available = available;
        }

        @Override
        public boolean purchase() {
            if (available <= 0) {
                return false;
            }

            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }

            available--;
            return true;
        }

        @Override
        public int getAvailable() {
            return available;
        }
    }

    static class SynchronizedStock implements Stock {
        private int available;

        SynchronizedStock(int available) {
            this.available = available;
        }

        @Override
        public synchronized boolean purchase() {
            if (available <= 0) {
                return false;
            }

            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }

            available--;
            return true;
        }

        @Override
        public synchronized int getAvailable() {
            return available;
        }
    }

    static class Customer implements Runnable {
        private final String name;
        private final int attempts;
        private final Stock stock;
        private int successfulPurchases;
        private int failedPurchases;

        Customer(String name, int attempts, Stock stock) {
            this.name = name;
            this.attempts = attempts;
            this.stock = stock;
        }

        @Override
        public void run() {
            for (int i = 0; i < attempts; i++) {
                if (stock.purchase()) {
                    successfulPurchases++;
                } else {
                    failedPurchases++;
                }
            }
        }

        String getName() {
            return name;
        }

        int getSuccessfulPurchases() {
            return successfulPurchases;
        }

        int getFailedPurchases() {
            return failedPurchases;
        }
    }
}
