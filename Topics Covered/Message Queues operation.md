# Message Queues (Kafka Deep Dive)

## What is Kafka?

Apache Kafka is an open-source **distributed event streaming platform** that can be used either as a **message queue** or as a **stream processing system**.

- Used by 80% of Fortune 100 companies
- Excels in high performance, scalability, and durability
- Handles vast volumes of data in real-time

---

## Core Concepts

### Motivating Example

Imagine a World Cup statistics website:
1. Events occur (goals, bookings, substitutions)
2. **Producer** places events on a queue
3. **Consumer** reads events and updates the website

**Problem:** When traffic scales massively, single server can't keep up.

### Solution: Kafka's Key Ideas

| Concept | Description |
|---------|-------------|
| **Partitions** | Distribute queue across servers. Events with same key go to same partition (preserving order) |
| **Consumer Groups** | Each partition assigned to exactly one consumer in the group (prevents duplicate processing) |
| **Topics** | Logical grouping for different event types (soccer events, basketball events, etc.) |

---

## Basic Terminology

| Term | Definition |
|------|------------|
| **Cluster** | Multiple brokers working together |
| **Broker** | Individual server (physical or virtual) storing data and serving clients |
| **Partition** | Ordered, immutable sequence of messages (like a log file) |
| **Topic** | Logical grouping of partitions |
| **Producer** | Writes data to topics |
| **Consumer** | Reads data from topics |
| **Offset** | Sequential identifier for message's position in a partition |

### Topic vs Partition

- **Topic:** Logical grouping of messages
- **Partition:** Physical grouping of messages (can be on different brokers)
- A topic can have multiple partitions for scaling

---

## How Kafka Works

### Message Structure

A message (record) consists of:
1. **Value** (payload) - the actual data
2. **Key** - determines which partition receives the message
3. **Timestamp** - when message was created/ingested
4. **Headers** - key-value metadata pairs

### Message Flow

1. **Producer sends message** to a topic
2. **Partition determination:** Kafka hashes the key → `partition = hash(key) % num_partitions`
3. **Broker assignment:** Kafka metadata determines which broker hosts the partition
4. **Message appended** to partition log (append-only)
5. **Consumers poll** for new messages (pull-based model)

### Why Append-Only Design?

- **Immutability:** Messages cannot be altered, simplifying replication
- **Efficiency:** Minimizes disk seek times
- **Scalability:** Easy to add partitions and distribute load

---

## Replication and Durability

### Leader-Follower Model

- Each partition has a **leader replica** (handles all writes)
- **Follower replicas** passively replicate from leader
- If leader fails, a follower can be promoted

### Acknowledgments (acks setting)

| Setting | Behavior | Durability |
|---------|----------|------------|
| `acks=0` | Don't wait for acknowledgment | Lowest |
| `acks=1` | Wait for leader only | Medium |
| `acks=all` | Wait for all in-sync replicas | Highest |

**Common replication factor:** 3 (1 leader + 2 followers)

---

## Message Queue vs Stream

| Mode | Behavior |
|------|----------|
| **Message Queue** | Each message processed by one consumer in group, then "consumed" |
| **Stream** | Log retained, can be replayed, multiple consumer groups can read independently |

---

## When to Use Kafka

### As a Message Queue

- **Decouple producer and consumer** for independent scaling
- **Ensure message ordering** (e.g., virtual waiting queue for Ticketmaster)
- **Asynchronous processing** (e.g., YouTube video transcoding)

### As a Stream

- **Multiple consumers** need the same data simultaneously
- **Real-time processing** of continuous data flow
- **Event replay** capability needed

---

## Scalability

### Single Broker Limits

- ~1TB storage
- ~1M messages/second (depends on message size)
- Recommended: Keep messages under 1MB

### Anti-Pattern: Don't Store Large Blobs

❌ Don't put videos in Kafka
✅ Store videos in S3, put S3 location in Kafka message

### Scaling Strategies

1. **Partitioning Strategy (Main Focus)**
   - Choose partition key wisely
   - Bad key = hot partitions overwhelmed with traffic
   - Good keys are evenly distributed

2. **Add More Brokers**
   - Ensure topics have sufficient partitions to utilize new brokers
   - Under-partitioned = can't take advantage of new brokers

---

## Handling Hot Partitions

**Scenario:** Nike's Lebron James ad gets 100x more traffic than others.

### Solutions

| Strategy | Description |
|----------|-------------|
| **Compound Key** | Use ad_id + region/user_segment to distribute |
| **Random Salting** | Add random number to key (complicates aggregation) |
| **No Key** | Let Kafka distribute evenly (loses ordering guarantee) |
| **Back Pressure** | Slow down producer when lag is high |

---

## Fault Tolerance

### Kafka is "Always Available, Sometimes Consistent"

More realistic question: "What happens when a consumer goes down?"

### Consumer Failure Handling

1. **Rebalancing:** Partitions redistributed among remaining consumers
2. **Offset Management:** Consumer commits offset after processing
   - On restart, reads last committed offset
   - May reprocess some messages (at-least-once delivery)

### When to Commit Offsets

**Trade-off:** Don't commit until you're sure work is complete.

**Example (Web Crawler):** Don't commit until HTML is stored in blob storage.

**Best Practice:** Keep consumer work as small as possible to minimize redo on failure.

---

## Handling Retries and Errors

### Producer Retries

```javascript
const producer = kafka.producer({
  retry: {
    retries: 5,
    initialRetryTime: 100,
  },
  idempotent: true, // Prevents duplicates
});
```

### Consumer Retries

Kafka doesn't support consumer retries out of the box.

**Pattern:**
1. Failed messages → Retry Topic
2. Separate consumer processes retry topic
3. After X retries → Dead Letter Queue (DLQ)

> **Note:** AWS SQS has built-in retry and DLQ functionality.

---

## Performance Optimizations

### Batching

```javascript
await producer.send({
  topic: 'my_topic',
  messages: [
    { key: 'key1', value: 'message1' },
    { key: 'key2', value: 'message2' },
  ],
});
```

### Compression

- Compress messages before sending
- Reduces network bandwidth
- Options: gzip, snappy, lz4, zstd

---

## Interview Quick Reference

### When to Propose Kafka

| Use Case | Why |
|----------|-----|
| Decouple services | Independent scaling, fault isolation |
| Async processing | Handle spikes, process when ready |
| Event streaming | Multiple consumers, real-time processing |
| Message ordering | All related events on same partition |

### Key Design Decisions

1. **Partition key selection** (most important)
2. **Replication factor** (usually 3)
3. **Consumer group design**
4. **Retry/DLQ strategy**

### What Interviewers Want to Hear

- You understand **when** to use Kafka vs alternatives
- You can choose an appropriate **partition key**
- You know how to handle **failures** and **retries**
- You understand **trade-offs** (ordering vs distribution, durability vs latency)
