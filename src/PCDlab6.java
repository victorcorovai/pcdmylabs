import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class PCDlab6 {

    private static final int PRODUCERS_COUNT = 3; // X = 3
    private static final int CONSUMERS_COUNT = 4; // Y = 4
    private static final int TOTAL_OBJECTS = 45;  // Z = 45
    private static final int WAREHOUSE_CAPACITY = 5; // D = 5

    public static void main(String[] args) throws InterruptedException {
        Warehouse warehouse = new Warehouse(WAREHOUSE_CAPACITY, TOTAL_OBJECTS);
        List<Thread> threads = new ArrayList<>();

        for (int i = 1; i <= PRODUCERS_COUNT; i++) {
            Thread producer = new Thread(new Producer(warehouse), "Производитель-" + i);
            threads.add(producer);
            producer.start();
        }

        for (int i = 1; i <= CONSUMERS_COUNT; i++) {
            Thread consumer = new Thread(new Consumer(warehouse), "Потребитель-" + i);
            threads.add(consumer);
            consumer.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("=== Работа завершена. Произведено: " + warehouse.getProducedCount()
                + ", потреблено: " + warehouse.getConsumedCount() + " ===");
    }

    static class Warehouse {
        private final int capacity;
        private final int targetTotal;
        private final List<Integer> storage = new ArrayList<>();

        private int producedCount = 0;
        private int consumedCount = 0;
        private boolean fillingPhase = true;

        public Warehouse(int capacity, int targetTotal) {
            this.capacity = capacity;
            this.targetTotal = targetTotal;
        }

        public synchronized boolean produce(int oddNumber, String producerName) throws InterruptedException {
            while (!fillingPhase || producedCount >= targetTotal) {
                if (producedCount >= targetTotal && storage.isEmpty()) {
                    return false;
                }
                wait();
            }

            int remainingToTarget = targetTotal - producedCount;
            int batchTarget = Math.min(capacity, remainingToTarget);

            if (storage.size() < batchTarget) {
                storage.add(oddNumber);
                producedCount++;
                System.out.printf("[%s] произвел нечётное число: %d | На складе: %d/%d | Всего произведено: %d/%d%n",
                        producerName, oddNumber, storage.size(), batchTarget, producedCount, targetTotal);

                if (storage.size() == batchTarget) {
                    System.out.println(">>> СКЛАД ПОЛОН (объектов: " + storage.size() + "). Переход к потреблению.");
                    fillingPhase = false;
                }

                notifyAll();
                return true;
            }

            return producedCount < targetTotal;
        }

        public synchronized Integer consume(String consumerName) throws InterruptedException {
            while (fillingPhase || storage.isEmpty()) {
                if (consumedCount >= targetTotal) {
                    return null;
                }
                wait();
            }

            int item = storage.remove(storage.size() - 1);
            consumedCount++;
            System.out.printf("[%s] потребил число: %d | Осталось на складе: %d | Всего потреблено: %d/%d%n",
                    consumerName, item, storage.size(), consumedCount, targetTotal);

            if (storage.isEmpty()) {
                System.out.println(">>> СКЛАД ПУСТ. Переход к производству.");
                if (producedCount < targetTotal) {
                    fillingPhase = true;
                }
            }

            notifyAll();
            return item;
        }

        public synchronized int getProducedCount() {
            return producedCount;
        }

        public synchronized int getConsumedCount() {
            return consumedCount;
        }
    }

    static class Producer implements Runnable {
        private final Warehouse warehouse;

        public Producer(Warehouse warehouse) {
            this.warehouse = warehouse;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    int randomOdd = ThreadLocalRandom.current().nextInt(0, 500) * 2 + 1;
                    boolean ok = warehouse.produce(randomOdd, Thread.currentThread().getName());
                    if (!ok) {
                        break;
                    }
                    Thread.sleep(ThreadLocalRandom.current().nextInt(20, 80));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class Consumer implements Runnable {
        private final Warehouse warehouse;

        public Consumer(Warehouse warehouse) {
            this.warehouse = warehouse;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    Integer item = warehouse.consume(Thread.currentThread().getName());
                    if (item == null) {
                        break;
                    }
                    Thread.sleep(ThreadLocalRandom.current().nextInt(20, 80));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
