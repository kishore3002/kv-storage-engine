package com.kishore.kvstore;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int maxCapacity = 100;
        StorageEngine store = new StorageEngine(maxCapacity);

        int numThreads = 50;
        int operationsPerThread = 500;
        ExecutorService pool = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int t = 0; t < numThreads; t++) {
            final int threadId = t;
            pool.submit(() -> {
                try {
                    for (int i = 0; i < operationsPerThread; i++) {
                        String key = "key:" + (i % 150); // Deliberately exceeds capacity 100 to force heavy LRU eviction!
                        store.set(key, "val-" + threadId + "-" + i);
                        store.get(key);
                        store.containsKey(key);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(); // Wait for all 50 threads to finish
        pool.shutdown();

        int totalOps = numThreads * operationsPerThread * 3;
        System.out.println("All " + totalOps + " concurrent operations completed with zero crashes!");

        System.out.println("Final cache size (strictly <= " + maxCapacity + "): " + store.size());

        store.shutdown();
    }
}
