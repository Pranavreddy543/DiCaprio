# Consistent Hashing

## What Problem Does It Solve?

Consistent hashing solves the problem of **data redistribution when adding or removing servers** in a distributed system.

### The Problem with Simple Modulo Hashing

With simple modulo hashing: `database_id = hash(event_id) % number_of_databases`

**When you add/remove a server:**
- The number `N` changes
- Almost every key maps to a different server
- You'd have to move most of your data around
- This causes massive spikes in database load
- Users experience slow response times or can't access data

**Example:**
- Event #1234 used to map to database 1
- Now with `hash(1234) % 4 = 0`, it needs to move to database 0
- This isn't isolated - most data needs redistribution

---

## How Consistent Hashing Works

### The Hash Ring

1. **Create a hash ring** with a fixed number of points (typically 0 to 2^32 - 1)
2. **Place database nodes** on the ring at specific positions
3. **To find where data goes:** Hash the data ID, find that position on the ring, then move clockwise until you find a database

### What Happens When Nodes Change?

**Adding a Database:**
- Only data between the new node and its predecessor needs to move
- All other data stays exactly where it is
- Example: Adding a node might only require moving ~15% of data instead of ~90%

**Removing a Database:**
- Only the data on that database needs to relocate
- It moves to the next node clockwise
- Everything else stays put

---

## Virtual Nodes

### The Problem They Solve

When a database is removed, all its data goes to just one neighbor, potentially overloading it.

### How Virtual Nodes Work

Instead of placing each database at one point on the ring:
- Hash different variations: "DB1-vn1", "DB1-vn2", "DB1-vn3", etc.
- These map to multiple positions around the ring
- Virtual nodes get naturally intermixed

### Benefits

**When a node fails:**
- Its data gets distributed across multiple remaining databases
- Load is spread evenly instead of overwhelming one neighbor

**When adding a node:**
- The new node's virtual positions are spread around the ring
- It absorbs small chunks from multiple existing nodes
- Results in a more balanced cluster from the start

---

## Addressing Hot Spots

Even with virtual nodes, hot spots can occur when certain keys are far more popular than others.

### Key Distinction

- **Virtual nodes** prevent structural imbalance (uneven key distribution)
- **Replication and key salting** prevent workload imbalance (uneven traffic)

### Strategies for Hot Spots

1. **Read replicas:** Replicate popular keys across multiple nodes and load-balance reads
2. **Key-space salting:** Append random suffix to hot keys (e.g., `taylor-swift-{0..9}`) so they hash to different nodes
3. **Adaptive rebalancing:** Monitor traffic in real-time and move specific key ranges off overloaded nodes

---

## Data Movement in Practice

Consistent hashing tells you where data **should** live, but doesn't magically move it.

### How Real Systems Handle This

- Most distributed databases use **replication alongside consistent hashing**
- When a primary node fails, a **replica is promoted** via consensus (like Raft)
- **No data needs to move** for failures

**Data movement only happens during:**
- Planned membership changes (adding capacity)
- Permanently replacing a node to restore replication factor

---

## Real-World Usage

| System | Usage |
|--------|-------|
| DynamoDB | Partition placement |
| Apache Cassandra | Data distribution across the ring |
| CDNs | Determining which edge server caches content |
| Distributed Caches | Distributing keys across cache nodes |

**Note:** Not every system uses consistent hashing. Redis Cluster uses a **fixed hash slot approach** (16,384 slots using `CRC16(key) mod 16384`).

---

## When to Use in Interviews

### Most Common (Just Mention It)

When using DynamoDB, Cassandra, etc., mention that these systems use consistent hashing under the hood.

### Deep Dive Required (Infrastructure Interviews)

When designing from scratch:
- Distributed cache
- Distributed database
- Distributed message broker

### Key Points to Cover

1. Why consistent hashing beats simple modulo-based sharding
2. How virtual nodes improve load balancing
3. Strategies for handling node failures and additions
4. How hot spots arise and techniques to mitigate them
5. The relationship between consistent hashing and replication for fault tolerance

---

## Key Takeaway

> "The term 'consistent hashing' gets used loosely in practice. The core principle of **minimizing data movement during rebalancing** is what matters, even if the exact implementation differs from the textbook ring approach."
> — Martin Kleppmann, *Designing Data-Intensive Applications*
