# Multi-Threaded In-Memory Key-Value Storage Engine

A lightweight, Redis-inspired in-memory key-value storage engine built from scratch in **Core Java** (zero external frameworks), containerized with **Docker**, and deployed on **AWS EC2** via **Terraform** and **Jenkins**.

## Architecture & Progress
- [x] **Day 1:** O(1) LRU Cache eviction (`HashMap` + Doubly Linked List)
- [x] **Day 2:** Storage Engine & TTL Key Expiration (Lazy + Background Cleaner)
- [ ] **Day 3:** Thread Safety (`ReentrantReadWriteLock`)
- [ ] **Day 4:** Crash Recovery via Append-Only Write-Ahead Log (WAL)
- [ ] **Day 5:** Multi-Threaded TCP Server (`ServerSocket` + `ExecutorService`)
- [ ] **Day 6:** JUnit Test Suite & Concurrent Load Benchmarks
- [ ] **Day 7–8:** Docker Containerization, Terraform AWS Provisioning & Jenkins CI/CD

## How to Run Locally
```bash
javac -d bin src/main/java/com/kishore/kvstore/*.java
java -cp bin com.kishore.kvstore.Main
```
