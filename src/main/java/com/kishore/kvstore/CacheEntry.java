package com.kishore.kvstore;

public class CacheEntry{
    private final String value;
    private long expiryTimeMillis;

    public CacheEntry(String value){
        this.value = value;
        this.expiryTimeMillis = -1;
    }

    public CacheEntry(String value,long ttlSeconds){
        this.value = value;
        setTtlSeconds(ttlSeconds);
    }

    public String getValue(){
        return value;
    }

    public void setTtlSeconds(long ttlSeconds){
        if(ttlSeconds >0){
            this.expiryTimeMillis = System.currentTimeMillis()+(ttlSeconds * 1000L);
        }else{
            this.expiryTimeMillis = -1;
        }
    }
    public long getExpiryTimeMillis(){
        return expiryTimeMillis;
    }

    public boolean isExpired(){
        return expiryTimeMillis != -1 && System.currentTimeMillis() > expiryTimeMillis;
    }
}