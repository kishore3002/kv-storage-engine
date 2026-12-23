package com.kishore.kvstore;
import java.util.HashMap;
import java.util.Map;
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

    public String get(String key){
        if(!map.containsKey(key)){
            return null;
        }
        Node node = map.get(key);
        removeNode(node);
        addToFront(node);
        return node.value;
    }

    public void put(String key,String value){
        if(map.containsKey(key)){
            Node existing = map.get(key);
            existing.value = value;
            removeNode(existing);
            addToFront(existing);
            return;
        }

        if(map.size()>=capacity){
            Node lru = tail.prev;
            removeNode(lru);
            map.remove(lru.key);
        }
        Node node = new Node(key,value);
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
