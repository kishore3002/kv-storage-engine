package com.kishore.kvstore;
public class Node{
    String key;
    String value;
    Node prev;
    Node next;

    public Node(String key,String value){
        this.key = key;
        this.value = value;
    }
}