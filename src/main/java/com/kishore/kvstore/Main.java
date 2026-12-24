package com.kishore.kvstore;

public class Main {
    public static void main(String args[]) throws InterruptedException{
        // LRUCache cache = new LRUCache(2);
        // cache.put("user1","kishore");
        // cache.put("user2","jaga");
        // System.out.println("get user1 :"+cache.get("user1"));
        // cache.put("user3","prithiv");
        // System.out.println("get user2 (evicted) : "+cache.get("user2"));
        // System.out.println("get user1 (kept)  : "+cache.get("user1"));
        // System.out.println("get user3 (kept) : "+cache.get("user3"));
        StorageEngine store = new StorageEngine(3);
        store.set("user:1","kishore");
        store.set("otp:1","978654");
        store.expire("otp:1",2);
        System.out.println("Immediate GET otp:1  -> " + store.get("otp:1"));  // 987654
        System.out.println("Immediate GET user:1 -> " + store.get("user:1")); // Kishore

        System.out.println("Waiting 3 seconds for TTL expiration...");
        Thread.sleep(3000);

        System.out.println("After 3s GET otp:1   -> " + store.get("otp:1"));  // null (expired!)
        System.out.println("After 3s GET user:1  -> " + store.get("user:1")); // Kishore (still alive!)

        store.shutdown();

    }
    
}
