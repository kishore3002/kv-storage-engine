package com.kishore.kvstore;

public class Main {
    public static void main(String args[]){
        LRUCache cache = new LRUCache(2);
        cache.put("user1","kishore");
        cache.put("user2","jaga");
        System.out.println("get user1 :"+cache.get("user1"));
        cache.put("user3","prithiv");
        System.out.println("get user2 (evicted) : "+cache.get("user2"));
        System.out.println("get user1 (kept)  : "+cache.get("user1"));
        System.out.println("get user3 (kept) : "+cache.get("user3"));
    }
    
}
