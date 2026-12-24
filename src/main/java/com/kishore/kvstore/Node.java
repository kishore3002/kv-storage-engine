package com.kishore.kvstore;
public class Node{
    String key;
    CacheEntry entry;
    Node prev;
    Node next;

    public Node(String key,CacheEntry entry){
        this.key = key;
        this.entry = entry;
    }
}