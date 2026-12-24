package com.kishore.kvstore;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class StorageEngine {
    private final LRUCache cache;
    private final ScheduledExecutorService cleanerScheduler;

    public StorageEngine(int maxCapacity) {
        this.cache = new LRUCache(maxCapacity);
        this.cleanerScheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread t = new Thread(runnable, "ttl-cleaner-thread");
            t.setDaemon(true); // Daemon thread won't block JVM from exiting
            return t;
        });

        // Active TTL cleanup: sweeps expired keys every 2 seconds
        this.cleanerScheduler.scheduleAtFixedRate(this::evictExpiredKeys, 2, 2, TimeUnit.SECONDS);
    }

    public void set(String key, String value) {
        cache.put(key, new CacheEntry(value));
    }

    public String get(String key) {
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return null;
        }
        // Lazy TTL deletion: check expiration on read
        if (entry.isExpired()) {
            cache.remove(key);
            return null;
        }
        return entry.getValue();
    }

    public boolean del(String key) {
        return cache.remove(key);
    }

    public boolean expire(String key, long ttlSeconds) {
        CacheEntry entry = cache.get(key);
        if (entry == null || entry.isExpired()) {
            cache.remove(key);
            return false;
        }
        entry.setTtlSeconds(ttlSeconds);
        return true;
    }

    public int size() {
        return cache.size();
    }

    // Active TTL cleanup method run by background thread
    private void evictExpiredKeys() {
        for (String key : cache.getAllKeys()) {
            CacheEntry entry = cache.get(key);
            if (entry != null && entry.isExpired()) {
                cache.remove(key);
            }
        }
    }

    public void shutdown() {
        cleanerScheduler.shutdown();
    }
}
