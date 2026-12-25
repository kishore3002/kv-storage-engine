package com.kishore.kvstore;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
public class LRUCache {
    private Map<String,Node> map;
    private int capacity;
    private Node head;
    private Node tail;

    public LRUCache (int cap){
        this.capacity = cap;
        this.map = new HashMap<>();
        this.head = new Node(null,null);
        this.tail = new Node(null,null);
        head.next = tail;
        tail.prev = head;
    }

    public CacheEntry get(String key){
        if(!map.containsKey(key)){
            return null;
        }
        Node node = map.get(key);
        removeNode(node);
        addToFront(node);
        return node.entry;
    }

    // Reads entry without changing its LRU position (used by background cleaner & containskey)
     public CacheEntry peek(String key){
        Node node = map.get(key);
        return (node!=null)?node.entry : null;
    }

    public void put(String key,CacheEntry entry){
        if(map.containsKey(key)){
            Node existing = map.get(key);
            existing.entry = entry;
            removeNode(existing);
            addToFront(existing);
            return;
        }

        if(map.size()>=capacity){
            Node lru = tail.prev;
            removeNode(lru);
            map.remove(lru.key);
        }
        Node node = new Node(key,entry);
        addToFront(node);
        map.put(key,node);
    }

    public boolean remove(String key){
        if(!map.containsKey(key)){
            return false;
        }
        Node node = map.get(key);
        map.remove(key);
        removeNode(node);
        return true;
    }

    public int size(){
        return map.size();
    }

    public List<String> getAllKeys(){
        return new ArrayList<>(map.keySet());
    }

    private void removeNode(Node node){
        Node prevNode = node.prev;
        Node nextNode = node.next;
        prevNode.next = nextNode;
        nextNode.prev = prevNode;
    }

    private void addToFront(Node node){
        Node nextNode = head.next;
        head.next = node;
        node.prev = head;
        node.next = nextNode;
        nextNode.prev = node;
    }

   




}
