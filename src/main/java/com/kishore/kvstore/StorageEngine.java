package com.kishore.kvstore;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class StorageEngine {
    private final LRUCache cache;
    private final ReentrantReadWriteLock lock;
    private final ScheduledExecutorService cleanerScheduler;

    public StorageEngine(int maxCapacity) {
        this.cache = new LRUCache(maxCapacity);
        this.lock = new ReentrantReadWriteLock();
        this.cleanerScheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread t = new Thread(runnable, "ttl-cleaner-thread");
            t.setDaemon(true);
            return t;
        });

        // Active TTL cleanup: sweeps expired keys every 2 seconds
        this.cleanerScheduler.scheduleAtFixedRate(this::evictExpiredKeys, 2, 2, TimeUnit.SECONDS);
    }

    public void set(String key, String value) {
        lock.writeLock().lock();
        try {
            cache.put(key, new CacheEntry(value));
        } finally {
            lock.writeLock().unlock();
        }
    }

    public String get(String key) {
        // Uses writeLock because LRUCache.get() mutates Doubly Linked List pointers
        lock.writeLock().lock();
        try {
            CacheEntry entry = cache.get(key);
            if (entry == null) {
                return null;
            }
            if (entry.isExpired()) {
                cache.remove(key);
                return null;
            }
            return entry.getValue();
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean del(String key) {
        lock.writeLock().lock();
        try {
            return cache.remove(key);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean expire(String key, long ttlSeconds) {
        lock.writeLock().lock();
        try {
            CacheEntry entry = cache.peek(key);
            if (entry == null || entry.isExpired()) {
                cache.remove(key);
                return false;
            }
            entry.setTtlSeconds(ttlSeconds);
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // Pure read-only inspection: multiple threads can run containsKey() simultaneously!
    public boolean containsKey(String key) {
        lock.readLock().lock();
        try {
            CacheEntry entry = cache.peek(key);
            return entry != null && !entry.isExpired();
        } finally {
            lock.readLock().unlock();
        }
    }

    // Pure read-only inspection: multiple threads can run size() simultaneously!
    public int size() {
        lock.readLock().lock();
        try {
            return cache.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    private void evictExpiredKeys() {
        lock.writeLock().lock();
        try {
            for (String key : cache.getAllKeys()) {
                CacheEntry entry = cache.peek(key);
                if (entry != null && entry.isExpired()) {
                    cache.remove(key);
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void shutdown() {
        cleanerScheduler.shutdown();
    }
}
